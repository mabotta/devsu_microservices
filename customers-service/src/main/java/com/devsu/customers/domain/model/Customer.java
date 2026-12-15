package com.devsu.customers.domain.model;

import java.util.UUID;

public final class Customer extends Person {

    private final UUID customerId;
    private final String passwordHash;
    private CustomerStatus status;
    private long aggregateVersion;

    public Customer(
            UUID id,
            UUID customerId,
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber,
            String passwordHash,
            CustomerStatus status,
            long aggregateVersion) {
        super(id, firstName, lastName, gender, age, idNumber, address, phoneNumber);
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID is required.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash is required.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Customer status is required.");
        }
        if (aggregateVersion < 1) {
            throw new IllegalArgumentException("Aggregate version must be positive.");
        }
        this.customerId = customerId;
        this.passwordHash = passwordHash;
        this.status = status;
        this.aggregateVersion = aggregateVersion;
    }

    public void updateDetails(
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
        super.updateDetails(firstName, lastName, gender, age, idNumber, address, phoneNumber);
        aggregateVersion++;
    }

    public boolean changeStatus(CustomerStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Customer status is required.");
        }
        if (status == newStatus) {
            return false;
        }
        status = newStatus;
        aggregateVersion++;
        return true;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public CustomerStatus getStatus() {
        return status;
    }

    public long getAggregateVersion() {
        return aggregateVersion;
    }
}
