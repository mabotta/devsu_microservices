package com.devsu.accounts.infrastructure.persistence.repository;

import com.devsu.accounts.infrastructure.persistence.entity.CustomerReferenceEntity;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCustomerReferenceRepository extends JpaRepository<CustomerReferenceEntity, UUID> {
    Optional<CustomerReferenceEntity> findByFirstNameAndLastName(String firstName, String lastName);
}
