package com.devsu.accounts.infrastructure.persistence.entity;

import com.devsu.accounts.domain.model.FinancialTransaction;
import com.devsu.accounts.domain.model.TransactionType;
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
@Table(name = "financial_transaction", schema = "account_data")
public class FinancialTransactionEntity {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "transaction_date", nullable = false, updatable = false)
    private Instant transactionDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, updatable = false, length = 20)
    private TransactionType transactionType;
    @Column(name = "amount", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;
    @Column(name = "balance_after_transaction", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal balanceAfterTransaction;
    @Column(name = "account_id", nullable = false, updatable = false)
    private UUID accountId;
    @Column(name = "idempotency_key", nullable = false, unique = true, updatable = false)
    private UUID idempotencyKey;

    protected FinancialTransactionEntity() {
    }

    private FinancialTransactionEntity(FinancialTransaction transaction) {
        id = transaction.id();
        transactionDate = transaction.transactionDate();
        transactionType = transaction.transactionType();
        amount = transaction.amount();
        balanceAfterTransaction = transaction.balanceAfterTransaction();
        accountId = transaction.accountId();
        idempotencyKey = transaction.idempotencyKey();
    }

    public static FinancialTransactionEntity from(FinancialTransaction transaction) {
        return new FinancialTransactionEntity(transaction);
    }

    public FinancialTransaction toDomain() {
        return new FinancialTransaction(
                id, transactionDate, transactionType, amount, balanceAfterTransaction, accountId, idempotencyKey);
    }
}
