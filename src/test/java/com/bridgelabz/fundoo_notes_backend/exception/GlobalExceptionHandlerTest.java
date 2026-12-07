package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests global exception mappings and the resulting API error responses.
 * Checks HTTP status, message, and advice registration for handled failures.
 */
class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    // Confirms the handler is registered as REST controller advice.
    @Test void classHasRestControllerAdvice() { assertNotNull(GlobalExceptionHandler.class.getAnnotation(RestControllerAdvice.class)); }
    // Confirms duplicate registration maps to HTTP conflict.
    @Test void duplicateUserMapsToConflict() { var response = handler.handleUserAlreadyExists(new UserAlreadyExistsException("duplicate")); assertAll(() -> assertEquals(HttpStatus.CONFLICT, response.getStatusCode()), () -> assertEquals("duplicate", response.getBody().getMessage()), () -> assertEquals(409, response.getBody().getStatusCode())); }
    // Confirms unknown users map to HTTP not found.
    @Test void unknownUserMapsToNotFound() { var response = handler.handleUserNotFound(new UserNotFoundException("missing")); assertAll(() -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()), () -> assertEquals("missing", response.getBody().getMessage())); }
    // Confirms missing and inaccessible notes map to HTTP not found.
    @Test void missingNoteMapsToNotFound() { var response = handler.handleNoteNotFound(new NoteNotFoundException("Note not found")); assertAll(() -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()), () -> assertEquals("Note not found", response.getBody().getMessage())); }
    // Confirms invalid credentials map to HTTP unauthorized.
    @Test void invalidCredentialsMapToUnauthorized() { var response = handler.handleInvalidCredentials(new InvalidCredentialsException("invalid")); assertAll(() -> assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode()), () -> assertEquals("invalid", response.getBody().getMessage())); }
    // Confirms unexpected errors return a safe generic server message.
    @Test void unexpectedErrorReturnsSafeInternalError() { var response = handler.handleUnexpectedException(new IllegalStateException("secret detail")); assertAll(() -> assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode()), () -> assertEquals("An unexpected error occurred", response.getBody().getMessage()), () -> assertFalse(response.getBody().getMessage().contains("secret detail"))); }
    // Confirms the duplicate exception mapping is declared on its handler method.
    @Test void duplicateHandlerDeclaresExceptionMapping() throws NoSuchMethodException { assertEquals(UserAlreadyExistsException.class, GlobalExceptionHandler.class.getMethod("handleUserAlreadyExists", UserAlreadyExistsException.class).getAnnotation(ExceptionHandler.class).value()[0]); }
}
