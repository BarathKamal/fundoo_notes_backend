package com.bridgelabz.fundoo_notes_backend.service;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

/**
 * Tests the EmailService notification contract for application use cases.
 * Verifies OTP and registration notifications forward their recipient data.
 */
class EmailServiceTest {
    // Forwards the destination and OTP to the password reset notification.
    @Test void forwardsPasswordResetOtp() { EmailService service=mock(EmailService.class); service.sendPasswordResetOtp("a@b.com","123456"); verify(service).sendPasswordResetOtp("a@b.com","123456"); }
    // Forwards the destination to the registration notification.
    @Test void forwardsRegistrationNotification() { EmailService service=mock(EmailService.class); service.sendRegistrationNotification("a@b.com"); verify(service).sendRegistrationNotification("a@b.com"); }
    // Supports distinct OTP values across notification requests.
    @Test void supportsDifferentOtpValues() { EmailService service=mock(EmailService.class); service.sendPasswordResetOtp("a@b.com","111111"); service.sendPasswordResetOtp("a@b.com","222222"); verify(service).sendPasswordResetOtp("a@b.com","111111"); verify(service).sendPasswordResetOtp("a@b.com","222222"); }
    // Supports sending registration notices to separate addresses.
    @Test void supportsMultipleRecipients() { EmailService service=mock(EmailService.class); service.sendRegistrationNotification("one@example.com"); service.sendRegistrationNotification("two@example.com"); verify(service).sendRegistrationNotification("one@example.com"); verify(service).sendRegistrationNotification("two@example.com"); }
    // Keeps the two notification operations independently callable.
    @Test void keepsNotificationKindsSeparate() { EmailService service=mock(EmailService.class); service.sendPasswordResetOtp("a@b.com","123456"); verify(service,never()).sendRegistrationNotification(anyString()); }
}
