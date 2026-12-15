package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.application.service.StatementApplicationService.AccountStatement;
import java.util.List;
import java.util.UUID;

public record StatementResponse(
        CustomerSummary customer,
        List<AccountResponse> accounts,
        org.springframework.data.domain.Page<TransactionResponse> transactions) {

    public static StatementResponse from(AccountStatement statement) {
        var customer = statement.customer();
        return new StatementResponse(
                new CustomerSummary(
                        customer.customerId(),
                        customer.firstName(),
                        customer.lastName(),
                        customer.active()),
                statement.accounts().stream().map(AccountResponse::from).toList(),
                statement.transactions().map(TransactionResponse::from));
    }

    public record CustomerSummary(UUID customerId, String firstName, String lastName, boolean active) {
    }
}
