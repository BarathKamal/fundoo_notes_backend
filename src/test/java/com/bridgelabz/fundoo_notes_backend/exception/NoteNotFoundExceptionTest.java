package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests missing-note exception construction and message behavior.
 * Ensures absent and inaccessible notes share an unchecked failure type.
 */
class NoteNotFoundExceptionTest {
    // Confirms the exception preserves its supplied message.
    @Test void preservesSuppliedMessage() { assertEquals("Note not found", new NoteNotFoundException("Note not found").getMessage()); }
    // Confirms the exception is unchecked.
    @Test void extendsRuntimeException() { assertInstanceOf(RuntimeException.class, new NoteNotFoundException("missing")); }
    // Confirms the exception can be caught by its concrete type.
    @Test void canBeCaughtByConcreteType() { assertThrows(NoteNotFoundException.class, () -> { throw new NoteNotFoundException("missing"); }); }
    // Confirms the exception can be caught as a runtime exception.
    @Test void canBeCaughtAsRuntimeException() { assertThrows(RuntimeException.class, () -> { throw new NoteNotFoundException("missing"); }); }
    // Confirms the supplied message identifies the missing note.
    @Test void messageIdentifiesMissingNote() { assertTrue(new NoteNotFoundException("Note not found").getMessage().contains("Note")); }
}
