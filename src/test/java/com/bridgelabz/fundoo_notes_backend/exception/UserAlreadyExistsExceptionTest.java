package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests duplicate-user exception construction and message behavior.
 * Ensures registration failures carry useful messages as runtime exceptions.
 */
class UserAlreadyExistsExceptionTest {
    // Confirms the exception preserves its supplied message.
    @Test void preservesSuppliedMessage() { assertEquals("Email is already registered", new UserAlreadyExistsException("Email is already registered").getMessage()); }
    // Confirms the exception is unchecked.
    @Test void extendsRuntimeException() { assertInstanceOf(RuntimeException.class, new UserAlreadyExistsException("duplicate")); }
    // Confirms the exception can be thrown and caught by its concrete type.
    @Test void canBeCaughtByConcreteType() { assertThrows(UserAlreadyExistsException.class, () -> { throw new UserAlreadyExistsException("duplicate"); }); }
    // Confirms the exception can be caught as a runtime exception.
    @Test void canBeCaughtAsRuntimeException() { assertThrows(RuntimeException.class, () -> { throw new UserAlreadyExistsException("duplicate"); }); }
    // Confirms the supplied message is not replaced with an unrelated value.
    @Test void messageIdentifiesDuplicateEmail() { assertTrue(new UserAlreadyExistsException("Email is already registered").getMessage().contains("Email")); }
}
