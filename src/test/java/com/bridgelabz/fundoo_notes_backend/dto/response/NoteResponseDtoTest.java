package com.bridgelabz.fundoo_notes_backend.dto.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests note response construction and content/state field accessors.
 * Verifies note details and lifecycle flags are represented correctly.
 */
class NoteResponseDtoTest {
    // Confirms the no-argument constructor creates an empty response.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new NoteResponseDto()); }
    // Confirms the all-arguments constructor assigns every response field.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new NoteResponseDto(3L, "Title", "Details", true, false, true); assertAll(() -> assertEquals(3L, dto.getId()), () -> assertEquals("Title", dto.getTitle()), () -> assertEquals("Details", dto.getDescription()), () -> assertTrue(dto.isPinned()), () -> assertFalse(dto.isArchived()), () -> assertTrue(dto.isTrashed())); }
    // Confirms ID accessor preserves the note identifier.
    @Test void idAccessorRoundTripsValue() { var dto = new NoteResponseDto(); dto.setId(3L); assertEquals(3L, dto.getId()); }
    // Confirms title and description accessors preserve content.
    @Test void contentAccessorsRoundTripValues() { var dto = new NoteResponseDto(); dto.setTitle("Title"); dto.setDescription("Details"); assertAll(() -> assertEquals("Title", dto.getTitle()), () -> assertEquals("Details", dto.getDescription())); }
    // Confirms the pinned accessor can turn on the flag.
    @Test void pinnedAccessorRoundTripsValue() { var dto = new NoteResponseDto(); dto.setPinned(true); assertTrue(dto.isPinned()); }
    // Confirms the archived accessor can turn on the flag.
    @Test void archivedAccessorRoundTripsValue() { var dto = new NoteResponseDto(); dto.setArchived(true); assertTrue(dto.isArchived()); }
    // Confirms the trashed accessor can turn on the flag.
    @Test void trashedAccessorRoundTripsValue() { var dto = new NoteResponseDto(); dto.setTrashed(true); assertTrue(dto.isTrashed()); }
}
