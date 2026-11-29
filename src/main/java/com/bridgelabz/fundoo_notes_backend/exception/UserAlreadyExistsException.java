package com.bridgelabz.fundoo_notes_backend.exception;

/**
 * Indicates that an attempted registration uses an existing email address.
 * This exception is mapped to an HTTP conflict response by the global handler.
 */

// UC7: Add Global Exception Classes and Handler
public class UserAlreadyExistsException extends RuntimeException {

    // Creates the exception with a user-facing duplicate-email message.
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
