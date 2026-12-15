package com.devsu.accounts.domain.model;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException() {
        super("The account does not have sufficient funds.");
    }
}
