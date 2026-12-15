package com.devsu.accounts.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FinancialTransaction(
        UUID id,
        Instant transactionDate,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balanceAfterTransaction,
        UUID accountId,
        UUID idempotencyKey) {
}
