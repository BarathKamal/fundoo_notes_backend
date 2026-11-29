package com.bridgelabz.fundoo_notes_backend.exception;

/**
 * Indicates that no user exists for the requested login identity.
 * This exception is mapped to an HTTP not-found response by the global handler.
 */

// UC7: Add Global Exception Classes and Handler
public class UserNotFoundException extends RuntimeException {

    // Creates the exception with a user-facing not-found message.
    public UserNotFoundException(String message) {
        super(message);
    }
}
