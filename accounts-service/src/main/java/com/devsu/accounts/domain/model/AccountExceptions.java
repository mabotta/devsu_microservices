package com.devsu.accounts.domain.model;

import java.util.UUID;

public final class AccountExceptions {

    private AccountExceptions() {
    }

    public static class AccountNotFoundException extends RuntimeException {
        public AccountNotFoundException(UUID accountId) {
            super("No se encontró la cuenta %s.".formatted(accountId));
        }
    }

    public static class TransactionNotFoundException extends RuntimeException {
        public TransactionNotFoundException(UUID transactionId) {
            super("No se encontró la transacción %s.".formatted(transactionId));
        }
    }

    public static class CustomerReferenceNotAvailableException extends RuntimeException {
        public CustomerReferenceNotAvailableException(UUID customerId) {
            super("El cliente %s no está disponible en la referencia local de clientes.".formatted(customerId));
        }
    }

    public static class AccountConflictException extends RuntimeException {
        public AccountConflictException(String message) {
            super(message);
        }
    }
}
