package com.bridgelabz.fundoo_notes_backend.service.impl;

import org.springframework.stereotype.Component;

/**
 * Composes plain-text messages for Fundoo Notes email notifications.
 * Keeps message wording separate from SMTP transport.
 */

// UC23: SMTP and Mailpit Integration
@Component
public class EmailTemplateService {

    // Provides the password-reset email subject.
    public String passwordResetSubject() {
        return "Fundoo Notes password reset";
    }

    // Composes the password-reset message with the generated OTP and expiry window.
    public String passwordResetBody(String otp) {
        return "Your Fundoo Notes password reset code is " + otp
                + ". It expires in 10 minutes. If you did not request a reset, you can ignore this email.";
    }

    // Provides the registration notification subject.
    public String registrationSubject() {
        return "Welcome to Fundoo Notes";
    }

    // Composes a registration notification without introducing account verification.
    public String registrationBody() {
        return "Your Fundoo Notes account has been created successfully.";
    }
}
