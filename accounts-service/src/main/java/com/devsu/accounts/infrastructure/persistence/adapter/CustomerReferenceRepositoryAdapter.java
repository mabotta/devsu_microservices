package com.devsu.accounts.infrastructure.persistence.adapter;

import com.devsu.accounts.application.port.CustomerReferenceRepository;
import com.devsu.accounts.domain.model.CustomerReference;
import com.devsu.accounts.infrastructure.persistence.entity.CustomerReferenceEntity;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataCustomerReferenceRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerReferenceRepositoryAdapter implements CustomerReferenceRepository {
    private final SpringDataCustomerReferenceRepository repository;

    public CustomerReferenceRepositoryAdapter(SpringDataCustomerReferenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<CustomerReference> findById(UUID customerId) {
        return repository.findById(customerId).map(CustomerReferenceEntity::toDomain);
    }
}
