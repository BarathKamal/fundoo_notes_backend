package com.bridgelabz.fundoo_notes_backend.messaging;

import com.bridgelabz.fundoo_notes_backend.service.EmailService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoMoreInteractions;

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

    // Forwards each received email address to the notification service.
    @Test void forwardsMultipleQueueRecipients() {
        EmailService service=mock(EmailService.class); UserRegistrationListener listener=new UserRegistrationListener(service);
        listener.handleRegistration("first@example.com"); listener.handleRegistration("second@example.com");
        verify(service).sendRegistrationNotification("first@example.com"); verify(service).sendRegistrationNotification("second@example.com");
    }

    // Preserves the recipient address exactly as received from the queue.
    @Test void preservesRecipientText() {
        EmailService service=mock(EmailService.class); new UserRegistrationListener(service).handleRegistration("User@Example.com");
        verify(service).sendRegistrationNotification("User@Example.com");
    }

    // Does not request password reset mail when handling registration messages.
    @Test void doesNotSendPasswordResetOtp() {
        EmailService service=mock(EmailService.class); new UserRegistrationListener(service).handleRegistration("new@example.com");
        verify(service,never()).sendPasswordResetOtp(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString());
    }

    // Confirms the listener subscribes to the registration queue.
    @Test void subscribesToRegistrationQueue() throws Exception {
        var method=UserRegistrationListener.class.getMethod("handleRegistration",String.class);
        org.springframework.jms.annotation.JmsListener annotation=method.getAnnotation(org.springframework.jms.annotation.JmsListener.class);
        org.junit.jupiter.api.Assertions.assertEquals("user.registration.queue",annotation.destination());
    }

    // Sends exactly one registration notification for one queue message.
    @Test void sendsOneNotificationPerMessage() {
        EmailService service=mock(EmailService.class); new UserRegistrationListener(service).handleRegistration("one@example.com");
        verify(service).sendRegistrationNotification("one@example.com"); verifyNoMoreInteractions(service);
    }
}
