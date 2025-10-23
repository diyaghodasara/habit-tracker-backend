package com.example.habittracker.exception;

/**
 * Exception thrown when user is not authorized to perform an operation.
 */
public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }

    public ForbiddenOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ForbiddenOperationException() {
        super("Operation not permitted");
    }
}
