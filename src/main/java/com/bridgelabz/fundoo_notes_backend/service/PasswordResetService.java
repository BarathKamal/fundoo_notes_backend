package com.bridgelabz.fundoo_notes_backend.service;

/**
 * Defines reusable password-reset operations backed by Redis OTP caching and email delivery.
 * OTP generation, expiry, validation, and password replacement stay in the existing flow.
 */

// UC17: Token and OTP Caching
public interface PasswordResetService {

    // Generates and caches an OTP for an existing user email.
    void requestReset(String email);

    // Validates an OTP and replaces the user's password when verification succeeds.
    void resetPassword(String email, String otp, String newPassword);
}
