package com.example.habittracker.exception;

/**
 * Exception thrown when user is not authenticated.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnauthorizedException() {
        super("Authentication required");
    }
}
