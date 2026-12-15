package com.devsu.accounts.infrastructure.persistence.entity;

import com.devsu.accounts.domain.model.CustomerReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_reference", schema = "account_data")
public class CustomerReferenceEntity {
    @Id
    @Column(name = "customer_id", nullable = false, updatable = false)
    private UUID customerId;
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    @Column(name = "active", nullable = false)
    private boolean active;
    @Column(name = "aggregate_version", nullable = false)
    private long aggregateVersion;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CustomerReferenceEntity() {
    }

    public CustomerReferenceEntity(CustomerReference reference) {
        customerId = reference.customerId();
        updateFrom(reference);
    }

    public void updateFrom(CustomerReference reference) {
        firstName = reference.firstName();
        lastName = reference.lastName();
        active = reference.active();
        aggregateVersion = reference.aggregateVersion();
        updatedAt = reference.updatedAt();
    }

    public CustomerReference toDomain() {
        return new CustomerReference(customerId, firstName, lastName, active, aggregateVersion, updatedAt);
    }
}
