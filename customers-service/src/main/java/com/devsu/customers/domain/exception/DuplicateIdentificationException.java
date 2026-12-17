package com.devsu.customers.domain.exception;

public class DuplicateIdentificationException extends RuntimeException {

    public DuplicateIdentificationException(String idNumber) {
        super("Ya existe una persona con el número de identificación %s.".formatted(idNumber));
    }
}
