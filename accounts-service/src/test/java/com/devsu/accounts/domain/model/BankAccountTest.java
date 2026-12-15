package com.devsu.accounts.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BankAccountTest {

    @Test
    void createsAccountWithInitialAndCurrentBalance() {
        BankAccount account = account("2000.00");

        assertEquals(new BigDecimal("2000.00"), account.getInitialBalance());
        assertEquals(new BigDecimal("2000.00"), account.getCurrentBalance());
    }

    @Test
    void appliesDepositAndWithdrawalToAvailableBalance() {
        BankAccount account = account("2000.00");

        account.applyAmount(new BigDecimal("600.00"));
        account.applyAmount(new BigDecimal("-575.00"));

        assertEquals(new BigDecimal("2025.00"), account.getCurrentBalance());
    }

    @Test
    void rejectsWithdrawalThatWouldOverdrawAccount() {
        BankAccount account = account("100.00");

        assertThrows(InsufficientFundsException.class, () -> account.applyAmount(new BigDecimal("-100.01")));
        assertEquals(new BigDecimal("100.00"), account.getCurrentBalance());
    }

    private BankAccount account(String balance) {
        return new BankAccount(
                UUID.randomUUID(),
                "478758",
                AccountType.SAVINGS,
                new BigDecimal(balance),
                new BigDecimal(balance),
                AccountStatus.ACTIVE,
                UUID.randomUUID());
    }
}
