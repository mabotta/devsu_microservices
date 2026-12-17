package com.devsu.accounts.application.service;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerReferenceRepository;
import com.devsu.accounts.domain.model.AccountExceptions.AccountConflictException;
import com.devsu.accounts.domain.model.AccountExceptions.AccountNotFoundException;
import com.devsu.accounts.domain.model.AccountExceptions.CustomerReferenceNotAvailableException;
import com.devsu.accounts.domain.model.AccountStatus;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.BankAccount;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountApplicationService {
    private final AccountRepository accountRepository;
    private final CustomerReferenceRepository customerReferenceRepository;

    public AccountApplicationService(
            AccountRepository accountRepository,
            CustomerReferenceRepository customerReferenceRepository) {
        this.accountRepository = accountRepository;
        this.customerReferenceRepository = customerReferenceRepository;
    }

    @Transactional
    public BankAccount create(CreateAccountCommand command) {
        var customer = customerReferenceRepository.findById(command.customerId())
                .filter(reference -> reference.active())
                .orElseThrow(() -> new CustomerReferenceNotAvailableException(command.customerId()));
        if (accountRepository.findByAccountNumber(command.accountNumber()).isPresent()) {
            throw new AccountConflictException("El número de cuenta ya está en uso.");
        }
        BankAccount account = new BankAccount(
                UUID.randomUUID(), command.accountNumber(), command.accountType(),
                command.initialBalance(), command.initialBalance(), AccountStatus.ACTIVE, customer.customerId());
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Page<BankAccount> findAll(UUID customerId, Pageable pageable) {
        return customerId == null
                ? accountRepository.findAll(pageable)
                : accountRepository.findByCustomerId(customerId, pageable);
    }

    @Transactional(readOnly = true)
    public BankAccount findById(UUID accountId) {
        return getAccount(accountId);
    }

    @Transactional
    public BankAccount updateType(UUID accountId, AccountType accountType) {
        BankAccount account = getAccount(accountId);
        account.updateType(accountType);
        return accountRepository.save(account);
    }

    @Transactional
    public BankAccount changeStatus(UUID accountId, AccountStatus status) {
        BankAccount account = getAccount(accountId);
        account.changeStatus(status);
        return accountRepository.save(account);
    }

    private BankAccount getAccount(UUID accountId) {
        return accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    public record CreateAccountCommand(
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            UUID customerId) {
    }
}
