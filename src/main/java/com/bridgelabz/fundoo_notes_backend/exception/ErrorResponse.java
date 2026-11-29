package com.bridgelabz.fundoo_notes_backend.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents a consistent API error response returned by the global handler.
 * Includes a message, HTTP status code, and the time of the error.
 */

// UC7: Add Global Exception Classes and Handler
@Getter
@Setter
@AllArgsConstructor
public class ErrorResponse {

    private String message;
    private int statusCode;
    private LocalDateTime timestamp;
}
