package com.udea.bancoudea.config;

import com.udea.bancoudea.entity.Customer;
import com.udea.bancoudea.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// OPCIONAL: crea un par de clientes de ejemplo al arrancar (solo si la tabla
// esta vacia) para poder probar grantCredit de inmediato. Puede eliminarse.
@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository customerRepository;

    public DataLoader(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() == 0) {
            Customer c1 = new Customer(null, "1001", "Laura", "Perez", 5000000.0);
            Customer c2 = new Customer(null, "1002", "Carlos", "Gomez", 8000000.0);
            customerRepository.save(c1);
            customerRepository.save(c2);
        }
    }
}
