package com.bridgelabz.fundoo_notes_backend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * Centralizes REST API exception handling and produces consistent error responses.
 * Prevents internal exception details from being exposed to API consumers.
 */

// UC10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
// UC7: Add Global Exception Classes and Handler
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Creates an error response for the supplied HTTP status and message.
    private ErrorResponse createErrorResponse(String message, HttpStatus status) {
        return new ErrorResponse(message, status.value(), LocalDateTime.now());
    }

    // Handles attempts to register an email that already exists.
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException exception) {
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(createErrorResponse(exception.getMessage(), status));
    }

    // Handles requests for notes that do not exist or are owned by another user.
    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoteNotFound(NoteNotFoundException exception) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status).body(createErrorResponse(exception.getMessage(), status));
    }

    // Handles login attempts for an unknown user.
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException exception) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status).body(createErrorResponse(exception.getMessage(), status));
    }

    // Handles invalid login passwords and credentials.
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException exception) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status).body(createErrorResponse(exception.getMessage(), status));
    }

    // Returns a safe service-unavailable response when outbound email delivery fails.
    @ExceptionHandler(EmailDeliveryException.class)
    public ResponseEntity<ErrorResponse> handleEmailDeliveryFailure(EmailDeliveryException exception) {
        HttpStatus status = HttpStatus.SERVICE_UNAVAILABLE;
        logger.error("Outbound email delivery failed");
        return ResponseEntity.status(status)
                .body(createErrorResponse("Email delivery is temporarily unavailable", status));
    }

    // Handles request DTO bean-validation failures and returns the first clear field message.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .orElse("Invalid request data");
        return ResponseEntity.status(status).body(createErrorResponse(message, status));
    }

    // Handles unexpected server exceptions without exposing internal details.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {
        logger.error("Unexpected application error", exception);
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status)
                .body(createErrorResponse("An unexpected error occurred", status));
    }
}
