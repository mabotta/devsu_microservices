package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.FinancialTransaction;
import com.devsu.accounts.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID transactionId,
        Instant transactionDate,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balanceAfterTransaction,
        UUID accountId) {
    public static TransactionResponse from(FinancialTransaction transaction) {
        return new TransactionResponse(
                transaction.id(),
                transaction.transactionDate(),
                transaction.transactionType(),
                transaction.amount(),
                transaction.balanceAfterTransaction(),
                transaction.accountId());
    }
}
