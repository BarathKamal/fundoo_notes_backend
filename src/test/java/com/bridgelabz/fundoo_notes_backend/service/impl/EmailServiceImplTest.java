package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.exception.EmailDeliveryException;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.mockito.ArgumentCaptor;

/**
 * Verifies email content and SMTP failure propagation with a mocked sender.
 * These tests do not require a running SMTP server or Mailpit instance.
 */

// UC23: SMTP and Mailpit Integration
class EmailServiceImplTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final EmailServiceImpl emailService = new EmailServiceImpl(
            mailSender,
            new EmailTemplateService(),
            "noreply@fundoo.local"
    );

    // Verifies that the password reset notification contains the OTP and expiry guidance.
    @Test
    void sendsPasswordResetOtpEmail() {
        emailService.sendPasswordResetOtp("user@example.com", "123456");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();
        assertEquals("noreply@fundoo.local", message.getFrom());
        assertEquals("user@example.com", message.getTo()[0]);
        assertEquals("Fundoo Notes password reset", message.getSubject());
        org.junit.jupiter.api.Assertions.assertTrue(message.getText().contains("123456"));
        org.junit.jupiter.api.Assertions.assertTrue(message.getText().contains("10 minutes"));
    }

    // Verifies that registration sends a welcome notice without a verification workflow.
    @Test
    void sendsRegistrationNotification() {
        emailService.sendRegistrationNotification("new-user@example.com");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();
        assertEquals("new-user@example.com", message.getTo()[0]);
        assertEquals("Welcome to Fundoo Notes", message.getSubject());
        org.junit.jupiter.api.Assertions.assertTrue(message.getText().contains("created successfully"));
    }

    // Verifies SMTP exceptions are propagated as an application delivery failure.
    @Test
    void propagatesSmtpFailure() {
        doThrow(new MailSendException("SMTP unavailable")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(EmailDeliveryException.class,
                () -> emailService.sendPasswordResetOtp("user@example.com", "123456"));
    }

    // Verifies registration mail uses the configured sender address.
    @Test
    void usesConfiguredSenderForRegistrationNotification() {
        emailService.sendRegistrationNotification("new-user@example.com");
        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        assertEquals("noreply@fundoo.local", messageCaptor.getValue().getFrom());
    }

    // Verifies registration SMTP failures are wrapped consistently.
    @Test
    void propagatesRegistrationSmtpFailure() {
        doThrow(new MailSendException("SMTP unavailable")).when(mailSender).send(any(SimpleMailMessage.class));
        assertThrows(EmailDeliveryException.class,
                () -> emailService.sendRegistrationNotification("new-user@example.com"));
    }
}
