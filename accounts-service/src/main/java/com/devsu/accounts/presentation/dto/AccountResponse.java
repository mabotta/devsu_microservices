package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.AccountStatus;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.BankAccount;
import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID accountId,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        AccountStatus status,
        UUID customerId) {
    public static AccountResponse from(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getInitialBalance(),
                account.getCurrentBalance(),
                account.getStatus(),
                account.getCustomerId());
    }
}
