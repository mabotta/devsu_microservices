package com.devsu.accounts.infrastructure.config;

import com.devsu.accounts.application.service.AccountApplicationService;
import com.devsu.accounts.application.service.TransactionApplicationService;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.BankAccount;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataAccountRepository;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataCustomerReferenceRepository;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataTransactionRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class DemoAccountSeeder {
    private final SpringDataCustomerReferenceRepository customerReferences;
    private final SpringDataAccountRepository accounts;
    private final SpringDataTransactionRepository transactions;
    private final AccountApplicationService accountService;
    private final TransactionApplicationService transactionService;

    public DemoAccountSeeder(
            SpringDataCustomerReferenceRepository customerReferences,
            SpringDataAccountRepository accounts,
            SpringDataTransactionRepository transactions,
            AccountApplicationService accountService,
            TransactionApplicationService transactionService) {
        this.customerReferences = customerReferences;
        this.accounts = accounts;
        this.transactions = transactions;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @Scheduled(fixedDelayString = "${demo.seed-poll-interval-ms:2000}")
    public void seedWhenCustomerReferencesArrive() {
        seedAccount("478758", AccountType.SAVINGS, "2000.00", "Jose", "Lema",
                "-575.00", UUID.fromString("00000000-0000-4000-8000-000000000001"));
        seedAccount("225487", AccountType.CHECKING, "100.00", "Marianela", "Montalvo",
                "600.00", UUID.fromString("00000000-0000-4000-8000-000000000002"));
        seedAccount("495878", AccountType.SAVINGS, "0.00", "Juan", "Osorio",
                "15.00", UUID.fromString("00000000-0000-4000-8000-000000000003"));
        seedAccount("496825", AccountType.SAVINGS, "540.00", "Marianela", "Montalvo",
                "-540.00", UUID.fromString("00000000-0000-4000-8000-000000000004"));
        seedAccount("585545", AccountType.CHECKING, "1000.00", "Jose", "Lema", null, null);
    }

    private void seedAccount(
            String accountNumber, AccountType accountType, String initialBalance,
            String firstName, String lastName, String transactionAmount, UUID idempotencyKey) {
        var customer = customerReferences.findByFirstNameAndLastName(firstName, lastName);
        if (customer.isEmpty() || !customer.get().toDomain().active()) {
            return;
        }
        BankAccount account = accounts.findByAccountNumber(accountNumber)
                .map(entity -> entity.toDomain())
                .orElseGet(() -> accountService.create(new AccountApplicationService.CreateAccountCommand(
                        accountNumber, accountType, new BigDecimal(initialBalance),
                        customer.get().toDomain().customerId())));
        if (transactionAmount != null && !transactions.existsByIdempotencyKey(idempotencyKey)) {
            transactionService.register(new TransactionApplicationService.RegisterTransactionCommand(
                    account.getId(), new BigDecimal(transactionAmount), idempotencyKey));
        }
    }
}
