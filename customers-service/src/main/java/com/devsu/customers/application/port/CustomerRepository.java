package com.devsu.customers.application.port;

import com.devsu.customers.domain.model.Customer;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(UUID customerId);

    Page<Customer> findAll(Pageable pageable);

    boolean existsByIdNumber(String idNumber);
}
