package com.udea.bancoudea.controller;

import com.udea.bancoudea.DTO.CreditDTO;
import com.udea.bancoudea.entity.CreditStatus;
import com.udea.bancoudea.entity.CreditType;
import com.udea.bancoudea.service.CreditService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class CreditController {

    private final CreditService creditService;

    public CreditController(CreditService creditService) {
        this.creditService = creditService;
    }

    // ===================== QUERIES =====================

    @QueryMapping
    public List<CreditDTO> allCredits() {
        return creditService.getAllCredits();
    }

    @QueryMapping
    public CreditDTO creditById(@Argument Long id) {
        return creditService.getCreditById(id);
    }

    @QueryMapping
    public List<CreditDTO> creditsByCategory(@Argument CreditType creditType) {
        return creditService.getCreditsByCategory(creditType);
    }

    @QueryMapping
    public List<CreditDTO> creditsByAccount(@Argument String accountNumber) {
        return creditService.getCreditsByAccount(accountNumber);
    }

    // ===================== MUTATIONS =====================

    @MutationMapping
    public CreditDTO grantCredit(@Argument String accountNumber,
                                 @Argument CreditType creditType,
                                 @Argument Double amount,
                                 @Argument Integer termMonths) {
        return creditService.grantCredit(accountNumber, creditType, amount, termMonths);
    }

    @MutationMapping
    public CreditDTO updateCreditStatus(@Argument Long id, @Argument CreditStatus status) {
        return creditService.updateCreditStatus(id, status);
    }
}
