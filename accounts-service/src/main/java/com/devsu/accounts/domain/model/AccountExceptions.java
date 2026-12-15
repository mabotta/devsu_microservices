package com.devsu.accounts.domain.model;

import java.util.UUID;

public final class AccountExceptions {

    private AccountExceptions() {
    }

    public static class AccountNotFoundException extends RuntimeException {
        public AccountNotFoundException(UUID accountId) {
            super("Account %s was not found.".formatted(accountId));
        }
    }

    public static class TransactionNotFoundException extends RuntimeException {
        public TransactionNotFoundException(UUID transactionId) {
            super("Transaction %s was not found.".formatted(transactionId));
        }
    }

    public static class CustomerReferenceNotAvailableException extends RuntimeException {
        public CustomerReferenceNotAvailableException(UUID customerId) {
            super("Customer %s is not available in the local customer reference.".formatted(customerId));
        }
    }

    public static class AccountConflictException extends RuntimeException {
        public AccountConflictException(String message) {
            super(message);
        }
    }
}
