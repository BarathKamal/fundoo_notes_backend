package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests note creation request construction and content accessors.
 * Checks that title and optional description values are preserved.
 */
class NoteRequestDtoTest {
    // Confirms the no-argument constructor creates an empty request.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new NoteRequestDto()); }
    // Confirms the all-arguments constructor assigns note content.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new NoteRequestDto("Title", "Details"); assertAll(() -> assertEquals("Title", dto.getTitle()), () -> assertEquals("Details", dto.getDescription())); }
    // Confirms the title accessor preserves its value.
    @Test void titleAccessorRoundTripsValue() { var dto = new NoteRequestDto(); dto.setTitle("Title"); assertEquals("Title", dto.getTitle()); }
    // Confirms the description accessor preserves its value.
    @Test void descriptionAccessorRoundTripsValue() { var dto = new NoteRequestDto(); dto.setDescription("Details"); assertEquals("Details", dto.getDescription()); }
    // Confirms title validation metadata is present.
    @Test void titleHasNotBlankConstraint() { try { assertNotNull(NoteRequestDto.class.getDeclaredField("title").getAnnotation(jakarta.validation.constraints.NotBlank.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
}
