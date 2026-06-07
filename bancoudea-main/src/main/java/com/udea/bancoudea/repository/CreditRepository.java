package com.udea.bancoudea.repository;

import com.udea.bancoudea.entity.Credit;
import com.udea.bancoudea.entity.CreditType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditRepository extends JpaRepository<Credit, Long> {

    // Listado de creditos por categoria/tipo
    List<Credit> findByCreditType(CreditType creditType);

    // Listado de creditos de un cliente por su numero de cuenta
    List<Credit> findByCustomer_AccountNumber(String accountNumber);
}
