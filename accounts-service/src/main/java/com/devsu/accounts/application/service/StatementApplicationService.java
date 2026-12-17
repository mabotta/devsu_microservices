package com.devsu.accounts.application.service;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerReferenceRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.model.AccountExceptions.CustomerReferenceNotAvailableException;
import com.devsu.accounts.domain.model.BankAccount;
import com.devsu.accounts.domain.model.CustomerReference;
import com.devsu.accounts.domain.model.FinancialTransaction;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatementApplicationService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerReferenceRepository customerReferenceRepository;

    public StatementApplicationService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            CustomerReferenceRepository customerReferenceRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerReferenceRepository = customerReferenceRepository;
    }

    @Transactional(readOnly = true)
    public AccountStatement generate(UUID customerId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior o igual a la fecha de fin.");
        }
        CustomerReference customer = customerReferenceRepository.findById(customerId)
                .orElseThrow(() -> new CustomerReferenceNotAvailableException(customerId));
        List<BankAccount> accounts = accountRepository.findByCustomerId(customerId);
        List<UUID> accountIds = accounts.stream().map(BankAccount::getId).toList();
        Page<FinancialTransaction> transactions = accountIds.isEmpty()
                ? Page.empty(pageable)
                : transactionRepository.findPageByAccountsAndDateRange(
                        accountIds,
                        startDate.atStartOfDay().toInstant(ZoneOffset.UTC),
                        endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusNanos(1),
                        pageable);
        return new AccountStatement(customer, accounts, transactions);
    }

    public record AccountStatement(
            CustomerReference customer,
            List<BankAccount> accounts,
            Page<FinancialTransaction> transactions) {
    }
}
