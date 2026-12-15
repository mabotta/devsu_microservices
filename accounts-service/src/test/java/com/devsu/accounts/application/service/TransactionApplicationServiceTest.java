package com.devsu.accounts.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerReferenceRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.model.AccountStatus;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.BankAccount;
import com.devsu.accounts.domain.model.FinancialTransaction;
import com.devsu.accounts.domain.model.InsufficientFundsException;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionApplicationServiceTest {
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CustomerReferenceRepository customerReferenceRepository;
    private TransactionApplicationService service;

    @BeforeEach
    void setUp() {
        service = new TransactionApplicationService(
                accountRepository, transactionRepository, customerReferenceRepository);
    }

    @Test
    void registersDepositAndPersistsResultingBalance() {
        UUID accountId = UUID.randomUUID();
        UUID idempotencyKey = UUID.randomUUID();
        BankAccount account = account(accountId, "100.00");
        when(accountRepository.findByIdForUpdate(accountId)).thenReturn(Optional.of(account));
        when(transactionRepository.findByIdempotencyKey(idempotencyKey)).thenReturn(Optional.empty());
        when(transactionRepository.save(any(FinancialTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FinancialTransaction transaction = service.register(
                new TransactionApplicationService.RegisterTransactionCommand(
                        accountId, new BigDecimal("600.00"), idempotencyKey));

        assertEquals(new BigDecimal("700.00"), transaction.balanceAfterTransaction());
        verify(accountRepository).save(account);
        ArgumentCaptor<FinancialTransaction> captor = ArgumentCaptor.forClass(FinancialTransaction.class);
        verify(transactionRepository).save(captor.capture());
        assertEquals(new BigDecimal("700.00"), captor.getValue().balanceAfterTransaction());
    }

    @Test
    void rejectsWithdrawalWithoutSavingAccountOrTransaction() {
        UUID accountId = UUID.randomUUID();
        UUID idempotencyKey = UUID.randomUUID();
        BankAccount account = account(accountId, "100.00");
        when(accountRepository.findByIdForUpdate(accountId)).thenReturn(Optional.of(account));
        when(transactionRepository.findByIdempotencyKey(idempotencyKey)).thenReturn(Optional.empty());

        assertThrows(InsufficientFundsException.class, () -> service.register(
                new TransactionApplicationService.RegisterTransactionCommand(
                        accountId, new BigDecimal("-100.01"), idempotencyKey)));

        verify(accountRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
        assertEquals(new BigDecimal("100.00"), account.getCurrentBalance());
    }

    private BankAccount account(UUID id, String balance) {
        return new BankAccount(
                id,
                "478758",
                AccountType.SAVINGS,
                new BigDecimal(balance),
                new BigDecimal(balance),
                AccountStatus.ACTIVE,
                UUID.randomUUID());
    }
}
