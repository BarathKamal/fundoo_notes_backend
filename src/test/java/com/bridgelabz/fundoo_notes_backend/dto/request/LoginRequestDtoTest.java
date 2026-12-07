package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests login request DTO construction and credential accessors.
 * Ensures email and password values remain available to authentication logic.
 */
class LoginRequestDtoTest {
    // Confirms the no-argument constructor initializes an empty DTO.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new LoginRequestDto()); }
    // Confirms the all-arguments constructor assigns both credentials.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new LoginRequestDto("asha@example.com", "secret"); assertAll(() -> assertEquals("asha@example.com", dto.getEmail()), () -> assertEquals("secret", dto.getPassword())); }
    // Confirms the email accessor preserves its value.
    @Test void emailAccessorRoundTripsValue() { var dto = new LoginRequestDto(); dto.setEmail("asha@example.com"); assertEquals("asha@example.com", dto.getEmail()); }
    // Confirms the password accessor preserves its value.
    @Test void passwordAccessorRoundTripsValue() { var dto = new LoginRequestDto(); dto.setPassword("secret"); assertEquals("secret", dto.getPassword()); }
    // Confirms login email validation metadata is present.
    @Test void emailFieldHasEmailConstraint() { try { assertNotNull(LoginRequestDto.class.getDeclaredField("email").getAnnotation(jakarta.validation.constraints.Email.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
}
