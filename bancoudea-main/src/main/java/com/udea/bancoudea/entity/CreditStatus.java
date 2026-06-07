package com.udea.bancoudea.entity;

// Estados posibles por los que pasa un credito
public enum CreditStatus {
    PENDING,      // Pendiente
    APPROVED,     // Aprobado
    REJECTED,     // Rechazado
    DISBURSED,    // Desembolsado
    PAID,         // Pagado
    IN_ARREARS    // En mora
}
