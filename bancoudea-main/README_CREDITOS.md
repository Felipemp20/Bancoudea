# Módulo de Créditos GraphQL — Banco UDEA (Laboratorio 6)

Este módulo **se agrega sobre tu proyecto `bancoudea` existente** (Spring Boot 3.3.10 / Java 17, clientes y transferencias por REST) e implementa el ejercicio del laboratorio: otorgar **diferentes tipos de crédito** a clientes, **consultar el estado** de un crédito y **listar todos los créditos por categoría**, todo expuesto por **GraphQL**, contenedorizado con **Docker** y monitoreado con **Actuator + Prometheus + Grafana**.

> Tu código original (Customer, Transaction, sus DTO/mappers y los endpoints REST) **no se modificó**. Solo se añadió el módulo de créditos, las dependencias de GraphQL/observabilidad y los archivos de despliegue.

---

## 1. Qué se agregó

| Capa | Archivo nuevo |
|------|----------------|
| entity | `Credit.java`, `CreditType.java` (enum), `CreditStatus.java` (enum) |
| DTO | `DTO/CreditDTO.java` |
| mapper (MapStruct) | `mapper/CreditMapper.java` |
| repository | `repository/CreditRepository.java` |
| service | `service/CreditService.java` |
| resolver GraphQL | `controller/CreditController.java` |
| esquema | `resources/graphql/schema.graphqls` |
| config (opcional) | `config/DataLoader.java` (siembra 2 clientes de prueba) |
| despliegue | `Dockerfile`, `docker-compose.yml`, `prometheus.yml` |

Se mantiene tu arquitectura por capas: **entity → DTO + MapStruct → service → resolver**. El `Credit` se relaciona con tu entidad `Customer` (`@ManyToOne`), y el `CreditMapper` aplana los datos del cliente (número de cuenta, nombre) en el `CreditDTO`.

Dependencias añadidas al `pom.xml`: `spring-boot-starter-graphql`, `spring-boot-starter-actuator`, `micrometer-registry-prometheus`, `spring-graphql-test`.

---

## 2. Diseño y documentación de la API (SDL)

Esquema completo en `src/main/resources/graphql/schema.graphqls`.

### Tipo `Credit`
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | ID! | Identificador del crédito |
| creditType | CreditType! | Categoría del crédito |
| status | CreditStatus! | Estado actual |
| amount | Float! | Monto |
| interestRate | Float! | Tasa efectiva anual (%) según el tipo |
| termMonths | Int! | Plazo en meses |
| requestDate | String! | Fecha/hora de solicitud (ISO-8601) |
| accountNumber | String! | Cuenta del cliente |
| customerFirstName | String! | Nombre del cliente |
| customerLastName | String! | Apellido del cliente |

### Enums
- `CreditType`: `MORTGAGE`, `VEHICLE`, `FREE_INVESTMENT`, `EDUCATIONAL`, `BUSINESS`
- `CreditStatus`: `PENDING`, `APPROVED`, `REJECTED`, `DISBURSED`, `PAID`, `IN_ARREARS`

### Queries
| Operación | Descripción |
|-----------|-------------|
| `allCredits: [Credit]` | Todos los créditos |
| `creditById(id: ID!): Credit` | **Estado/detalle** de un crédito |
| `creditsByCategory(creditType: CreditType!): [Credit]` | **Créditos por categoría** |
| `creditsByAccount(accountNumber: String!): [Credit]` | Créditos de un cliente |

### Mutations
| Operación | Descripción |
|-----------|-------------|
| `grantCredit(accountNumber, creditType, amount, termMonths): Credit` | **Otorga** un crédito (estado inicial `PENDING`, tasa según tipo) |
| `updateCreditStatus(id, status): Credit` | Cambia el estado del crédito |

Tasas asignadas automáticamente: MORTGAGE 11.5%, VEHICLE 13%, EDUCATIONAL 9.5%, BUSINESS 16%, FREE_INVESTMENT 22%.

---

## 3. Ejecución

### Con Docker Compose (recomendado)
```bash
docker-compose build
docker-compose up
```
Levanta `mysql`, `bancoudea`, `prometheus`, `grafana`.

| Servicio | URL |
|----------|-----|
| GraphiQL (IDE web) | http://localhost:8080/graphiql |
| Endpoint GraphQL | http://localhost:8080/graphql |
| REST clientes (tu código) | http://localhost:8080/api/customers |
| Actuator | http://localhost:8080/actuator |
| Métricas Prometheus | http://localhost:8080/actuator/prometheus |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin/admin) |

### Local (sin Docker)
Requiere MySQL en `localhost:3306` (usuario `root`/`root`). Luego:
```bash
./mvnw spring-boot:run
```

---

## 4. Pruebas (GraphiQL / Postman)

Abre **http://localhost:8080/graphiql**. El `DataLoader` ya crea los clientes con cuentas `1001` y `1002`. (Si lo eliminas, crea un cliente con `POST /api/customers`).

**Prueba 1 — Otorgar créditos de distintos tipos**
```graphql
mutation {
  grantCredit(accountNumber: "1001", creditType: MORTGAGE, amount: 150000000, termMonths: 240) {
    id creditType status amount interestRate termMonths requestDate
    accountNumber customerFirstName customerLastName
  }
}
```

**Prueba 2 — Consultar el estado de un crédito por ID**
```graphql
query {
  creditById(id: 1) { id creditType status amount interestRate accountNumber }
}
```

**Prueba 3 — Listar créditos por categoría**
```graphql
query {
  creditsByCategory(creditType: MORTGAGE) { id amount status accountNumber }
}
```

**Prueba 4 — Cambiar el estado de un crédito**
```graphql
mutation {
  updateCreditStatus(id: 1, status: APPROVED) { id status }
}
```

**Prueba 5 — Todos los créditos / créditos por cuenta**
```graphql
query {
  allCredits { id creditType status amount customerFirstName }
  creditsByAccount(accountNumber: "1001") { id creditType status }
}
```

En **Postman**: POST a `http://localhost:8080/graphql`, body tipo *GraphQL*. Importa `postman_collection.json`.

---

## 5. Observabilidad (Prometheus + Grafana)

1. La app expone métricas en `/actuator/prometheus`.
2. `prometheus.yml` hace scrape de `bancoudea:8080` cada 15 s. En Prometheus → **Status → Targets** debe verse **UP**.
3. En Grafana (admin/admin) → **Connections → Data Sources → Prometheus**, URL `http://prometheus:9090` (o `http://host.docker.internal:9090`), **Save & Test**.
4. **Dashboards → Import** → ID **4701** (JVM Micrometer), selecciona el data source de Prometheus.

---

## 6. Comandos Docker útiles
```bash
docker container ls
docker container logs bancoudea
docker exec -it <id_mysql> mysql -uroot -proot
# dentro de MySQL: use bancoudea; show tables; select * from credits;
```
