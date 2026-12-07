package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests password-reset request DTO construction and email accessors.
 * Confirms email validation annotations are retained on the request field.
 */
class PasswordResetRequestDtoTest {
    // Confirms the no-argument constructor creates an empty request.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new PasswordResetRequestDto()); }
    // Confirms the all-arguments constructor stores the email address.
    @Test void allArgumentsConstructorStoresEmail() { assertEquals("asha@example.com", new PasswordResetRequestDto("asha@example.com").getEmail()); }
    // Confirms the email accessor preserves its value.
    @Test void emailAccessorRoundTripsValue() { var dto = new PasswordResetRequestDto(); dto.setEmail("asha@example.com"); assertEquals("asha@example.com", dto.getEmail()); }
    // Confirms the email field has email validation metadata.
    @Test void emailHasEmailConstraint() { try { assertNotNull(PasswordResetRequestDto.class.getDeclaredField("email").getAnnotation(jakarta.validation.constraints.Email.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
    // Confirms the email field has a nonblank validation constraint.
    @Test void emailHasNotBlankConstraint() { try { assertNotNull(PasswordResetRequestDto.class.getDeclaredField("email").getAnnotation(jakarta.validation.constraints.NotBlank.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
}
