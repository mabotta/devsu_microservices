package com.devsu.customers.infrastructure.persistence.entity;

import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.CustomerStatus;
import com.devsu.customers.domain.model.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "customer", schema = "customer_data")
@PrimaryKeyJoinColumn(name = "person_id")
public class CustomerEntity extends PersonEntity {

    @Column(name = "customer_id", nullable = false, unique = true, updatable = false)
    private UUID customerId;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CustomerStatus status;

    @Column(name = "aggregate_version", nullable = false)
    private long aggregateVersion;

    protected CustomerEntity() {
    }

    private CustomerEntity(Customer customer) {
        super(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getGender(),
                customer.getAge(),
                customer.getIdNumber(),
                customer.getAddress(),
                customer.getPhoneNumber());
        customerId = customer.getCustomerId();
        passwordHash = customer.getPasswordHash();
        status = customer.getStatus();
        aggregateVersion = customer.getAggregateVersion();
    }

    public static CustomerEntity from(Customer customer) {
        return new CustomerEntity(customer);
    }

    public Customer toDomain() {
        return new Customer(
                getId(),
                customerId,
                getFirstName(),
                getLastName(),
                getGender(),
                getAge(),
                getIdNumber(),
                getAddress(),
                getPhoneNumber(),
                passwordHash,
                status,
                aggregateVersion);
    }

    public void updateFrom(Customer customer) {
        update(
                customer.getFirstName(),
                customer.getLastName(),
                customer.getGender(),
                customer.getAge(),
                customer.getIdNumber(),
                customer.getAddress(),
                customer.getPhoneNumber());
        status = customer.getStatus();
        aggregateVersion = customer.getAggregateVersion();
    }

    public UUID getCustomerId() {
        return customerId;
    }
}
