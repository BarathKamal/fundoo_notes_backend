package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests registration request DTO construction and field accessors.
 * Ensures the submitted registration values are preserved by the DTO.
 */
class UserRegisterRequestDtoTest {
    // Confirms the no-argument constructor initializes an empty DTO.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new UserRegisterRequestDto()); }
    // Confirms the all-arguments constructor assigns each registration value.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); assertAll(() -> assertEquals("Asha", dto.getFirstName()), () -> assertEquals("asha@example.com", dto.getEmail()), () -> assertEquals("secret", dto.getPassword())); }
    // Confirms the first-name accessor preserves its value.
    @Test void firstNameAccessorRoundTripsValue() { var dto = new UserRegisterRequestDto(); dto.setFirstName("Asha"); assertEquals("Asha", dto.getFirstName()); }
    // Confirms the email accessor preserves its value.
    @Test void emailAccessorRoundTripsValue() { var dto = new UserRegisterRequestDto(); dto.setEmail("asha@example.com"); assertEquals("asha@example.com", dto.getEmail()); }
    // Confirms the password accessor preserves its value.
    @Test void passwordAccessorRoundTripsValue() { var dto = new UserRegisterRequestDto(); dto.setPassword("secret"); assertEquals("secret", dto.getPassword()); }
    // Confirms registration email validation metadata is present.
    @Test void emailFieldHasEmailConstraint() { try { assertNotNull(UserRegisterRequestDto.class.getDeclaredField("email").getAnnotation(jakarta.validation.constraints.Email.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
}
