package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests note-created event construction and identifier accessors.
 * Ensures messaging payloads retain both note and owning-user IDs.
 */
class NoteCreatedEventTest {
    // Confirms the no-argument constructor creates an event.
    @Test void noArgumentConstructorCreatesEvent() { assertNotNull(new NoteCreatedEvent()); }
    // Confirms the all-arguments constructor stores both identifiers.
    @Test void allArgumentsConstructorStoresIds() { var event = new NoteCreatedEvent(3L, 7L); assertAll(() -> assertEquals(3L, event.getNoteId()), () -> assertEquals(7L, event.getUserId())); }
    // Confirms the note ID accessor preserves its value.
    @Test void noteIdAccessorRoundTripsValue() { var event = new NoteCreatedEvent(); event.setNoteId(3L); assertEquals(3L, event.getNoteId()); }
    // Confirms the user ID accessor preserves its value.
    @Test void userIdAccessorRoundTripsValue() { var event = new NoteCreatedEvent(); event.setUserId(7L); assertEquals(7L, event.getUserId()); }
    // Confirms the event keeps note and owner identifiers independently.
    @Test void noteAndUserIdsRemainDistinct() { var event = new NoteCreatedEvent(3L, 7L); assertNotEquals(event.getNoteId(), event.getUserId()); }
    // Confirms a new event starts without identifiers.
    @Test void noArgumentEventStartsEmpty() { var event = new NoteCreatedEvent(); assertAll(() -> assertNull(event.getNoteId()), () -> assertNull(event.getUserId())); }
}
