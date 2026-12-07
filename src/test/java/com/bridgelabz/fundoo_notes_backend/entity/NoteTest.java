package com.bridgelabz.fundoo_notes_backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Note entity mapping, owner relationship, and field accessors.
 * Confirms note content and state flags can be stored and retrieved.
 */
class NoteTest {
    // Confirms the entity maps to the notes table.
    @Test void entityUsesNotesTable() { assertAll(() -> assertNotNull(Note.class.getAnnotation(Entity.class)), () -> assertEquals("notes", Note.class.getAnnotation(Table.class).name())); }
    // Confirms a no-argument constructor creates an empty note.
    @Test void noArgumentConstructorCreatesNote() { assertNotNull(new Note()); }
    // Confirms the ID accessor stores and retrieves a note identifier.
    @Test void idAccessorRoundTripsValue() { Note note = new Note(); note.setId(3L); assertEquals(3L, note.getId()); }
    // Confirms the title accessor stores and retrieves note text.
    @Test void titleAccessorRoundTripsValue() { Note note = new Note(); note.setTitle("Reminder"); assertEquals("Reminder", note.getTitle()); }
    // Confirms the description accessor stores and retrieves note details.
    @Test void descriptionAccessorRoundTripsValue() { Note note = new Note(); note.setDescription("Call home"); assertEquals("Call home", note.getDescription()); }
    // Confirms all note state flags can be independently enabled.
    @Test void stateFlagsRoundTripValues() { Note note = new Note(); note.setPinned(true); note.setArchived(true); note.setTrashed(true); assertAll(() -> assertTrue(note.isPinned()), () -> assertTrue(note.isArchived()), () -> assertTrue(note.isTrashed())); }
    // Confirms a note retains its owning user.
    @Test void userAccessorRoundTripsOwner() { Note note = new Note(); User owner = new User(); note.setUser(owner); assertSame(owner, note.getUser()); }
}
