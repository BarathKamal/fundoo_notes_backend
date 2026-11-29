package com.bridgelabz.fundoo_notes_backend.exception;

/**
 * Indicates that supplied login credentials did not pass verification.
 * This exception is mapped to an HTTP unauthorized response by the global handler.
 */

// UC7: Add Global Exception Classes and Handler
public class InvalidCredentialsException extends RuntimeException {

    // Creates the exception with a user-facing invalid-credentials message.
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
