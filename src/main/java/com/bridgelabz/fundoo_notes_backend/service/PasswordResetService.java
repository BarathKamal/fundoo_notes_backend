package com.bridgelabz.fundoo_notes_backend.service;

/**
 * Defines reusable password-reset operations backed by Redis OTP caching.
 * It does not deliver email or SMS messages.
 */

// UC17: Token and OTP Caching
public interface PasswordResetService {

    // Generates and caches an OTP for an existing user email.
    void requestReset(String email);

    // Validates an OTP and replaces the user's password when verification succeeds.
    void resetPassword(String email, String otp, String newPassword);
}
