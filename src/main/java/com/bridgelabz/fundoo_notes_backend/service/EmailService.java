package com.bridgelabz.fundoo_notes_backend.service;

/**
 * Defines application email notifications delivered through the configured SMTP server.
 * Email content and transport are kept outside controllers and domain entities.
 */

// UC23: SMTP and Mailpit Integration
public interface EmailService {

    // Sends a password-reset OTP to the address associated with the reset request.
    void sendPasswordResetOtp(String email, String otp);

    // Sends a registration notification to a newly registered user's email address.
    void sendRegistrationNotification(String email);
}
