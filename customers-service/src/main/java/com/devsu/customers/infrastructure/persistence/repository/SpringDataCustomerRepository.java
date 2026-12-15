package com.devsu.customers.infrastructure.persistence.repository;

import com.devsu.customers.infrastructure.persistence.entity.CustomerEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCustomerRepository extends JpaRepository<CustomerEntity, UUID> {

    Optional<CustomerEntity> findByCustomerId(UUID customerId);

    boolean existsByIdNumber(String idNumber);
}
