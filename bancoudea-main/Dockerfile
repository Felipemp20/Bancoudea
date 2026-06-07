# ===== Etapa 1: compilacion =====
FROM maven:3.9.6-eclipse-temurin-17 AS build
COPY pom.xml /app/
COPY src /app/src/
WORKDIR /app
RUN mvn clean package -DskipTests

# ===== Etapa 2: ejecucion =====
FROM eclipse-temurin:17-jre-jammy
COPY --from=build /app/target/bancoudea-0.0.1-SNAPSHOT.jar /usr/local/lib/bancoudea.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/usr/local/lib/bancoudea.jar"]
