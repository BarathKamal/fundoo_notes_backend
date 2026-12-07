package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests reset confirmation DTO construction and credential accessors.
 * Verifies email, OTP, replacement password, and validation metadata.
 */
class PasswordResetConfirmDtoTest {
    // Confirms the no-argument constructor creates an empty request.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new PasswordResetConfirmDto()); }
    // Confirms the all-arguments constructor stores all confirmation values.
    @Test void allArgumentsConstructorStoresFields() { var dto = new PasswordResetConfirmDto("asha@example.com", "123456", "new-secret"); assertAll(() -> assertEquals("asha@example.com", dto.getEmail()), () -> assertEquals("123456", dto.getOtp()), () -> assertEquals("new-secret", dto.getNewPassword())); }
    // Confirms the email accessor preserves its value.
    @Test void emailAccessorRoundTripsValue() { var dto = new PasswordResetConfirmDto(); dto.setEmail("asha@example.com"); assertEquals("asha@example.com", dto.getEmail()); }
    // Confirms the OTP accessor preserves its value.
    @Test void otpAccessorRoundTripsValue() { var dto = new PasswordResetConfirmDto(); dto.setOtp("123456"); assertEquals("123456", dto.getOtp()); }
    // Confirms the replacement-password accessor preserves its value.
    @Test void newPasswordAccessorRoundTripsValue() { var dto = new PasswordResetConfirmDto(); dto.setNewPassword("new-secret"); assertEquals("new-secret", dto.getNewPassword()); }
    // Confirms the OTP field must not be blank.
    @Test void otpHasNotBlankConstraint() { try { assertNotNull(PasswordResetConfirmDto.class.getDeclaredField("otp").getAnnotation(jakarta.validation.constraints.NotBlank.class)); } catch (NoSuchFieldException exception) { fail(exception); } }
}
