package com.udea.bancoudea.service;

import com.udea.bancoudea.DTO.CreditDTO;
import com.udea.bancoudea.entity.Credit;
import com.udea.bancoudea.entity.CreditStatus;
import com.udea.bancoudea.entity.CreditType;
import com.udea.bancoudea.entity.Customer;
import com.udea.bancoudea.mapper.CreditMapper;
import com.udea.bancoudea.repository.CreditRepository;
import com.udea.bancoudea.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CreditService {

    private final CreditRepository creditRepository;
    private final CustomerRepository customerRepository;
    private final CreditMapper creditMapper;

    @Autowired
    public CreditService(CreditRepository creditRepository,
                         CustomerRepository customerRepository,
                         CreditMapper creditMapper) {
        this.creditRepository = creditRepository;
        this.customerRepository = customerRepository;
        this.creditMapper = creditMapper;
    }

    // Listar todos los creditos
    public List<CreditDTO> getAllCredits() {
        return creditRepository.findAll().stream()
                .map(creditMapper::toDTO).toList();
    }

    // Consultar el estado / detalle de un credito por ID
    public CreditDTO getCreditById(Long id) {
        return creditRepository.findById(id).map(creditMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Credito no encontrado"));
    }

    // Listar todos los creditos por categoria/tipo
    public List<CreditDTO> getCreditsByCategory(CreditType creditType) {
        return creditRepository.findByCreditType(creditType).stream()
                .map(creditMapper::toDTO).toList();
    }

    // Listar los creditos de un cliente por su numero de cuenta
    public List<CreditDTO> getCreditsByAccount(String accountNumber) {
        return creditRepository.findByCustomer_AccountNumber(accountNumber).stream()
                .map(creditMapper::toDTO).toList();
    }

    // Otorgar un nuevo credito a un cliente (estado inicial PENDING,
    // tasa de interes asignada automaticamente segun el tipo de credito)
    public CreditDTO grantCredit(String accountNumber, CreditType creditType,
                                 Double amount, Integer termMonths) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("El monto del credito debe ser mayor a cero");
        }
        if (termMonths == null || termMonths <= 0) {
            throw new IllegalArgumentException("El plazo en meses debe ser mayor a cero");
        }

        Customer customer = customerRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Cliente con cuenta " + accountNumber + " no encontrado"));

        Credit credit = new Credit();
        credit.setCustomer(customer);
        credit.setCreditType(creditType);
        credit.setAmount(amount);
        credit.setTermMonths(termMonths);
        credit.setStatus(CreditStatus.PENDING);
        credit.setInterestRate(interestRateFor(creditType));
        credit.setRequestDate(LocalDateTime.now());

        return creditMapper.toDTO(creditRepository.save(credit));
    }

    // Actualizar el estado de un credito (aprobar, rechazar, desembolsar, etc.)
    public CreditDTO updateCreditStatus(Long id, CreditStatus status) {
        Credit credit = creditRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Credito no encontrado"));
        credit.setStatus(status);
        return creditMapper.toDTO(creditRepository.save(credit));
    }

    // Tasa efectiva anual (%) de referencia segun la categoria del credito
    private Double interestRateFor(CreditType creditType) {
        return switch (creditType) {
            case MORTGAGE -> 11.5;
            case VEHICLE -> 13.0;
            case EDUCATIONAL -> 9.5;
            case BUSINESS -> 16.0;
            case FREE_INVESTMENT -> 22.0;
        };
    }
}
