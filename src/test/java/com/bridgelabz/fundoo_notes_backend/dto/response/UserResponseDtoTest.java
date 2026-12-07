package com.bridgelabz.fundoo_notes_backend.dto.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the safe user response DTO constructors and accessors.
 * Verifies user identity and profile fields are carried in responses.
 */
class UserResponseDtoTest {
    // Confirms the no-argument constructor initializes an empty response.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new UserResponseDto()); }
    // Confirms the all-arguments constructor assigns all response fields.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new UserResponseDto(9L, "Asha", "asha@example.com"); assertAll(() -> assertEquals(9L, dto.getId()), () -> assertEquals("Asha", dto.getFirstName()), () -> assertEquals("asha@example.com", dto.getEmail())); }
    // Confirms the ID accessor preserves its value.
    @Test void idAccessorRoundTripsValue() { var dto = new UserResponseDto(); dto.setId(9L); assertEquals(9L, dto.getId()); }
    // Confirms the first-name accessor preserves its value.
    @Test void firstNameAccessorRoundTripsValue() { var dto = new UserResponseDto(); dto.setFirstName("Asha"); assertEquals("Asha", dto.getFirstName()); }
    // Confirms the email accessor preserves its value.
    @Test void emailAccessorRoundTripsValue() { var dto = new UserResponseDto(); dto.setEmail("asha@example.com"); assertEquals("asha@example.com", dto.getEmail()); }
}
