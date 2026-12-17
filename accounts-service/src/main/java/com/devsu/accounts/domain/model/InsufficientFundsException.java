package com.devsu.accounts.domain.model;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException() {
        super("La cuenta no tiene fondos suficientes.");
    }
}
