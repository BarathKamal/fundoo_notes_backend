package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests missing-user exception construction and message behavior.
 * Ensures lookup failures remain unchecked and preserve their explanation.
 */
class UserNotFoundExceptionTest {
    // Confirms the exception preserves its supplied message.
    @Test void preservesSuppliedMessage() { assertEquals("User not found", new UserNotFoundException("User not found").getMessage()); }
    // Confirms the exception is unchecked.
    @Test void extendsRuntimeException() { assertInstanceOf(RuntimeException.class, new UserNotFoundException("missing")); }
    // Confirms the exception can be thrown and caught by its concrete type.
    @Test void canBeCaughtByConcreteType() { assertThrows(UserNotFoundException.class, () -> { throw new UserNotFoundException("missing"); }); }
    // Confirms the exception can be caught as a runtime exception.
    @Test void canBeCaughtAsRuntimeException() { assertThrows(RuntimeException.class, () -> { throw new UserNotFoundException("missing"); }); }
    // Confirms the supplied message identifies the missing user.
    @Test void messageIdentifiesMissingUser() { assertTrue(new UserNotFoundException("User not found").getMessage().contains("User")); }
}
