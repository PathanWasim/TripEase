package com.example.travel.exception;

import java.util.List;

/**
 * Custom exception for trip validation errors.
 * Provides detailed validation error information.
 */
public class TripValidationException extends RuntimeException {

    private final List<String> validationErrors;

    /**
     * Constructor with validation errors list
     * @param message the error message
     * @param validationErrors list of specific validation errors
     */
    public TripValidationException(String message, List<String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }

    /**
     * Constructor with message only
     * @param message the error message
     */
    public TripValidationException(String message) {
        super(message);
        this.validationErrors = List.of(message);
    }

    /**
     * Constructor with message and cause
     * @param message the error message
     * @param cause the underlying cause
     */
    public TripValidationException(String message, Throwable cause) {
        super(message, cause);
        this.validationErrors = List.of(message);
    }

    /**
     * Get the list of validation errors
     * @return list of validation error messages
     */
    public List<String> getValidationErrors() {
        return validationErrors;
    }

    /**
     * Get formatted validation errors as a single string
     * @return formatted error message
     */
    public String getFormattedErrors() {
        return String.join("; ", validationErrors);
    }
}