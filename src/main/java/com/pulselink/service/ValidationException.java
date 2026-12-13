package com.pulselink.service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown when donor input breaks one of the original validation rules.
 * Holds one message per field so forms and the REST API can show them.
 */
public class ValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super("Validation failed: " + fieldErrors);
        this.fieldErrors = new LinkedHashMap<>(fieldErrors);
    }

    public ValidationException(String field, String message) {
        this(Map.of(field, message));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    /** First error message, handy for a single notification. */
    public String firstMessage() {
        return fieldErrors.values().stream().findFirst().orElse("Invalid input!");
    }
}
