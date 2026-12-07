package com.bridgelabz.fundoo_notes_backend.exception;

/**
 * Indicates that an outbound application email could not be delivered.
 * The underlying transport cause is retained for internal diagnostics.
 */

// UC23: SMTP and Mailpit Integration
public class EmailDeliveryException extends RuntimeException {

    // Creates a safe application error while preserving the SMTP cause.
    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
