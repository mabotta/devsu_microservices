package com.devsu.accounts.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class BankAccount {

    private final UUID id;
    private final String accountNumber;
    private final UUID customerId;
    private final BigDecimal initialBalance;
    private BigDecimal currentBalance;
    private AccountType accountType;
    private AccountStatus status;

    public BankAccount(
            UUID id,
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            BigDecimal currentBalance,
            AccountStatus status,
            UUID customerId) {
        if (id == null || customerId == null) {
            throw new IllegalArgumentException("Se requieren los identificadores de la cuenta y del cliente.");
        }
        if (accountNumber == null || !accountNumber.matches("[A-Za-z0-9-]{1,34}")) {
            throw new IllegalArgumentException("El número de cuenta debe contener de 1 a 34 letras, dígitos o guiones.");
        }
        validateMoney(initialBalance, "El saldo inicial");
        validateMoney(currentBalance, "El saldo actual");
        if (initialBalance.signum() < 0 || currentBalance.signum() < 0) {
            throw new IllegalArgumentException("Los saldos de la cuenta no pueden ser negativos.");
        }
        if (accountType == null || status == null) {
            throw new IllegalArgumentException("Se requieren el tipo y el estado de la cuenta.");
        }
        this.id = id;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.initialBalance = initialBalance;
        this.currentBalance = currentBalance;
        this.status = status;
        this.customerId = customerId;
    }

    public void updateType(AccountType accountType) {
        if (accountType == null) {
            throw new IllegalArgumentException("Se requiere el tipo de cuenta.");
        }
        this.accountType = accountType;
    }

    public void changeStatus(AccountStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Se requiere el estado de la cuenta.");
        }
        this.status = status;
    }

    public void applyAmount(BigDecimal amount) {
        validateMoney(amount, "El monto de la transacción");
        if (amount.signum() == 0) {
            throw new IllegalArgumentException("El monto de la transacción no puede ser cero.");
        }
        BigDecimal updatedBalance = currentBalance.add(amount);
        if (updatedBalance.signum() < 0) {
            throw new InsufficientFundsException();
        }
        currentBalance = updatedBalance;
    }

    private static void validateMoney(BigDecimal value, String fieldName) {
        if (value == null || value.scale() > 2 || value.precision() > 19) {
            throw new IllegalArgumentException(fieldName + " debe tener como máximo 2 decimales y 19 dígitos.");
        }
    }

    public UUID getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public UUID getCustomerId() { return customerId; }
    public BigDecimal getInitialBalance() { return initialBalance; }
    public BigDecimal getCurrentBalance() { return currentBalance; }
    public AccountType getAccountType() { return accountType; }
    public AccountStatus getStatus() { return status; }
}
