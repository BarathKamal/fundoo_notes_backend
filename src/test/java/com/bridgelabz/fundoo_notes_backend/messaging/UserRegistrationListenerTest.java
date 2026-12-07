package com.bridgelabz.fundoo_notes_backend.messaging;

import com.bridgelabz.fundoo_notes_backend.service.EmailService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Verifies registration queue messages trigger an email notification.
 * The email transport is mocked so no SMTP service is required.
 */

// UC23: SMTP and Mailpit Integration
class UserRegistrationListenerTest {

    // Verifies the listener sends a notification to the registered email address.
    @Test
    void sendsRegistrationNotificationForQueueMessage() {
        EmailService emailService = mock(EmailService.class);
        UserRegistrationListener listener = new UserRegistrationListener(emailService);

        listener.handleRegistration("new-user@example.com");

        verify(emailService).sendRegistrationNotification("new-user@example.com");
    }
}
