package com.devsu.customers.infrastructure.persistence.adapter;

import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.infrastructure.persistence.entity.CustomerEntity;
import com.devsu.customers.infrastructure.persistence.repository.SpringDataCustomerRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final SpringDataCustomerRepository repository;

    public CustomerRepositoryAdapter(SpringDataCustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Customer save(Customer customer) {
        var existingEntity = repository.findById(customer.getId());
        if (existingEntity.isPresent()) {
            CustomerEntity entity = existingEntity.get();
            entity.updateFrom(customer);
            return repository.save(entity).toDomain();
        }
        return repository.save(CustomerEntity.from(customer)).toDomain();
    }

    @Override
    public Optional<Customer> findByCustomerId(UUID customerId) {
        return repository.findByCustomerId(customerId).map(CustomerEntity::toDomain);
    }

    @Override
    public Page<Customer> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(CustomerEntity::toDomain);
    }

    @Override
    public boolean existsByIdNumber(String idNumber) {
        return repository.existsByIdNumber(idNumber);
    }
}
