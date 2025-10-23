package com.example.habittracker.exception;

/**
 * Exception thrown when attempting to create a resource that already exists.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicateResourceException(String resourceType, String identifier, Object value) {
        super(String.format("%s with %s '%s' already exists", resourceType, identifier, value));
    }
}
