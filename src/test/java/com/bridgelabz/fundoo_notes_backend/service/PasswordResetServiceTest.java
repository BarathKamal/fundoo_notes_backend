package com.bridgelabz.fundoo_notes_backend.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the password reset service request and confirmation contract.
 * Verifies both operations accept the required email and credential values.
 */
class PasswordResetServiceTest {
    // Confirms the OTP request operation is declared.
    @Test void declaresResetRequest() { assertDoesNotThrow(() -> PasswordResetService.class.getMethod("requestReset", String.class)); }
    // Confirms reset requests return no value.
    @Test void requestResetReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, PasswordResetService.class.getMethod("requestReset", String.class).getReturnType()); }
    // Confirms password confirmation is declared.
    @Test void declaresPasswordConfirmation() { assertDoesNotThrow(() -> PasswordResetService.class.getMethod("resetPassword", String.class, String.class, String.class)); }
    // Confirms confirmation accepts email, OTP, and new password.
    @Test void confirmationAcceptsThreeStrings() throws NoSuchMethodException { assertEquals(3, PasswordResetService.class.getMethod("resetPassword", String.class, String.class, String.class).getParameterCount()); }
    // Confirms password confirmation returns no value.
    @Test void confirmationReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, PasswordResetService.class.getMethod("resetPassword", String.class, String.class, String.class).getReturnType()); }
}
