package com.udea.bancoudea.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.udea.bancoudea.entity.CreditStatus;
import com.udea.bancoudea.entity.CreditType;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreditDTO {
    private Long id;
    private CreditType creditType;
    private CreditStatus status;
    private Double amount;
    private Double interestRate;
    private Integer termMonths;
    private LocalDateTime requestDate;
    // Datos del cliente aplanados (provienen de la relacion Credit -> Customer)
    private String accountNumber;
    private String customerFirstName;
    private String customerLastName;

    public CreditDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CreditType getCreditType() { return creditType; }
    public void setCreditType(CreditType creditType) { this.creditType = creditType; }

    public CreditStatus getStatus() { return status; }
    public void setStatus(CreditStatus status) { this.status = status; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Double getInterestRate() { return interestRate; }
    public void setInterestRate(Double interestRate) { this.interestRate = interestRate; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getCustomerFirstName() { return customerFirstName; }
    public void setCustomerFirstName(String customerFirstName) { this.customerFirstName = customerFirstName; }

    public String getCustomerLastName() { return customerLastName; }
    public void setCustomerLastName(String customerLastName) { this.customerLastName = customerLastName; }
}
