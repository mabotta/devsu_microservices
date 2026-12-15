package com.devsu.customers.domain.exception;

public class DuplicateIdentificationException extends RuntimeException {

    public DuplicateIdentificationException(String idNumber) {
        super("A person with identification number %s already exists.".formatted(idNumber));
    }
}
