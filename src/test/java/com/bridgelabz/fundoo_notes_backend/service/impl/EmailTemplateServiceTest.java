package com.bridgelabz.fundoo_notes_backend.service.impl;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the plain-text subjects and bodies used by email notifications.
 * Checks OTP substitution, expiry guidance, and registration wording.
 */
class EmailTemplateServiceTest {
    private final EmailTemplateService templates=new EmailTemplateService();
    // Supplies the expected password reset subject.
    @Test void providesPasswordResetSubject() { assertEquals("Fundoo Notes password reset",templates.passwordResetSubject()); }
    // Includes the requested OTP in the reset body.
    @Test void includesOtpInResetBody() { assertTrue(templates.passwordResetBody("654321").contains("654321")); }
    // Includes the reset expiration guidance in the reset body.
    @Test void includesExpiryInResetBody() { assertTrue(templates.passwordResetBody("654321").contains("10 minutes")); }
    // Supplies the expected registration notification subject.
    @Test void providesRegistrationSubject() { assertEquals("Welcome to Fundoo Notes",templates.registrationSubject()); }
    // Confirms registration wording reports account creation without verification language.
    @Test void providesRegistrationBody() { assertTrue(templates.registrationBody().contains("created successfully")); assertFalse(templates.registrationBody().toLowerCase().contains("verify")); }
}
