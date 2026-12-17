package com.devsu.customers.domain.exception;

import java.util.UUID;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(UUID customerId) {
        super("No se encontró el cliente %s.".formatted(customerId));
    }
}
