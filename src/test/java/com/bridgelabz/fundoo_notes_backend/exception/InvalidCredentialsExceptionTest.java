package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests invalid-credentials exception construction and message behavior.
 * Ensures authentication failures remain unchecked and explain the rejection.
 */
class InvalidCredentialsExceptionTest {
    // Confirms the exception preserves its supplied message.
    @Test void preservesSuppliedMessage() { assertEquals("Invalid credentials", new InvalidCredentialsException("Invalid credentials").getMessage()); }
    // Confirms the exception is unchecked.
    @Test void extendsRuntimeException() { assertInstanceOf(RuntimeException.class, new InvalidCredentialsException("invalid")); }
    // Confirms the exception can be thrown and caught by its concrete type.
    @Test void canBeCaughtByConcreteType() { assertThrows(InvalidCredentialsException.class, () -> { throw new InvalidCredentialsException("invalid"); }); }
    // Confirms the exception can be caught as a runtime exception.
    @Test void canBeCaughtAsRuntimeException() { assertThrows(RuntimeException.class, () -> { throw new InvalidCredentialsException("invalid"); }); }
    // Confirms the supplied message identifies invalid credentials.
    @Test void messageIdentifiesCredentialFailure() { assertTrue(new InvalidCredentialsException("Invalid credentials").getMessage().contains("credentials")); }
}
