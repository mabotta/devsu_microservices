package com.devsu.accounts.infrastructure.persistence.entity;

import com.devsu.accounts.domain.model.AccountStatus;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.BankAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "account", schema = "account_data")
public class AccountEntity {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "account_number", nullable = false, unique = true, updatable = false, length = 34)
    private String accountNumber;
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;
    @Column(name = "initial_balance", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal initialBalance;
    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status;
    @Column(name = "customer_id", nullable = false, updatable = false)
    private UUID customerId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AccountEntity() {
    }

    private AccountEntity(BankAccount account) {
        id = account.getId();
        accountNumber = account.getAccountNumber();
        accountType = account.getAccountType();
        initialBalance = account.getInitialBalance();
        currentBalance = account.getCurrentBalance();
        status = account.getStatus();
        customerId = account.getCustomerId();
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    public static AccountEntity from(BankAccount account) {
        return new AccountEntity(account);
    }

    public BankAccount toDomain() {
        return new BankAccount(id, accountNumber, accountType, initialBalance, currentBalance, status, customerId);
    }

    public void updateFrom(BankAccount account) {
        accountType = account.getAccountType();
        currentBalance = account.getCurrentBalance();
        status = account.getStatus();
        updatedAt = Instant.now();
    }

}
