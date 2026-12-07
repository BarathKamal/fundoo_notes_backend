package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests note update request construction and editable content accessors.
 * Ensures title and description updates remain available to the service.
 */
class NoteUpdateRequestDtoTest {
    // Confirms the no-argument constructor creates an empty request.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new NoteUpdateRequestDto()); }
    // Confirms the all-arguments constructor stores editable content.
    @Test void allArgumentsConstructorStoresFields() { var dto = new NoteUpdateRequestDto("Title", "Details"); assertAll(() -> assertEquals("Title", dto.getTitle()), () -> assertEquals("Details", dto.getDescription())); }
    // Confirms the title accessor preserves its value.
    @Test void titleAccessorRoundTripsValue() { var dto = new NoteUpdateRequestDto(); dto.setTitle("Title"); assertEquals("Title", dto.getTitle()); }
    // Confirms the description accessor preserves its value.
    @Test void descriptionAccessorRoundTripsValue() { var dto = new NoteUpdateRequestDto(); dto.setDescription("Details"); assertEquals("Details", dto.getDescription()); }
    // Confirms title validation metadata is present.
    @Test void titleHasNotBlankConstraint() { try { assertNotNull(NoteUpdateRequestDto.class.getDeclaredField("title").getAnnotation(jakarta.validation.constraints.NotBlank.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
}
