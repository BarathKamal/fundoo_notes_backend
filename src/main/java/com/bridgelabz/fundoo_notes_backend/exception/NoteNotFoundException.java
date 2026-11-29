package com.bridgelabz.fundoo_notes_backend.exception;

/**
 * Indicates that a note does not exist or is not owned by the authenticated user.
 * This exception is mapped to an HTTP not-found response by the global handler.
 */

// UC10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
public class NoteNotFoundException extends RuntimeException {

    // Creates the exception with a user-facing note-not-found message.
    public NoteNotFoundException(String message) {
        super(message);
    }
}
