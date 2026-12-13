package com.pulselink.service;

/**
 * Thrown for the original duplicate checks:
 * "Donor ID already exists!" and "Phone number already registered!".
 * The REST API answers these with HTTP 409 Conflict.
 */
public class DuplicateDonorException extends RuntimeException {

    private final String field;

    public DuplicateDonorException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
