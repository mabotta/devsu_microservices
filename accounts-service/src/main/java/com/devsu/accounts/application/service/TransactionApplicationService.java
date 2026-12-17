package com.devsu.accounts.application.service;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerReferenceRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.model.AccountExceptions.CustomerReferenceNotAvailableException;
import com.devsu.accounts.domain.model.AccountExceptions.AccountConflictException;
import com.devsu.accounts.domain.model.AccountExceptions.AccountNotFoundException;
import com.devsu.accounts.domain.model.AccountStatus;
import com.devsu.accounts.domain.model.BankAccount;
import com.devsu.accounts.domain.model.FinancialTransaction;
import com.devsu.accounts.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionApplicationService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerReferenceRepository customerReferenceRepository;

    public TransactionApplicationService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            CustomerReferenceRepository customerReferenceRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerReferenceRepository = customerReferenceRepository;
    }

    @Transactional
    public FinancialTransaction register(RegisterTransactionCommand command) {
        BankAccount account = accountRepository.findByIdForUpdate(command.accountId())
                .orElseThrow(() -> new AccountNotFoundException(command.accountId()));
        var existingTransaction = transactionRepository.findByIdempotencyKey(command.idempotencyKey());
        if (existingTransaction.isPresent()) {
            FinancialTransaction existing = existingTransaction.get();
            if (existing.accountId().equals(command.accountId())
                    && existing.amount().compareTo(command.amount()) == 0) {
                return existing;
            }
            throw new AccountConflictException("La clave de idempotencia ya se utilizó para otra transacción.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountConflictException("No se permiten transacciones en cuentas inactivas.");
        }
        account.applyAmount(command.amount());
        accountRepository.save(account);
        TransactionType transactionType = command.amount().signum() > 0
                ? TransactionType.DEPOSIT
                : TransactionType.WITHDRAWAL;
        return transactionRepository.save(new FinancialTransaction(
                UUID.randomUUID(),
                Instant.now(),
                transactionType,
                command.amount(),
                account.getCurrentBalance(),
                account.getId(),
                command.idempotencyKey()));
    }

    @Transactional(readOnly = true)
    public FinancialTransaction findById(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new com.devsu.accounts.domain.model.AccountExceptions
                        .TransactionNotFoundException(transactionId));
    }

    @Transactional(readOnly = true)
    public Page<FinancialTransaction> find(
            UUID accountId,
            UUID customerId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {
        if ((startDate == null) != (endDate == null)) {
            throw new IllegalArgumentException("Las fechas de inicio y fin deben proporcionarse juntas.");
        }
        if (startDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior o igual a la fecha de fin.");
        }
        List<UUID> accountIds = null;
        if (customerId != null) {
            if (customerReferenceRepository.findById(customerId).isEmpty()) {
                throw new CustomerReferenceNotAvailableException(customerId);
            }
            accountIds = accountRepository.findByCustomerId(customerId).stream().map(BankAccount::getId).toList();
        }
        if (accountId != null) {
            accountIds = accountIds == null ? List.of(accountId) : accountIds.stream()
                    .filter(id -> id.equals(accountId)).toList();
        }
        if (accountIds != null && accountIds.isEmpty()) {
            return Page.empty(pageable);
        }
        if (startDate == null && endDate == null) {
            return accountIds == null
                    ? transactionRepository.findAll(pageable)
                    : transactionRepository.findByAccountIds(accountIds, pageable);
        }
        var start = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        var end = endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusNanos(1);
        return accountIds == null
                ? transactionRepository.findByDateRange(start, end, pageable)
                : transactionRepository.findByAccountIdsAndDateRange(accountIds, start, end, pageable);
    }

    public record RegisterTransactionCommand(UUID accountId, BigDecimal amount, UUID idempotencyKey) {
    }
}
