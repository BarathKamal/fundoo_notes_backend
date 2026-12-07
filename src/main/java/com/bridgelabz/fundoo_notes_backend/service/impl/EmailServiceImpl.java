package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.exception.EmailDeliveryException;
import com.bridgelabz.fundoo_notes_backend.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Delivers application email notifications using Spring's configured SMTP sender.
 * Message content is delegated to EmailTemplateService.
 */

// UC23: SMTP and Mailpit Integration
@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService emailTemplateService;
    private final String fromAddress;

    // Injects the SMTP sender, reusable templates, and configured sender address.
    public EmailServiceImpl(JavaMailSender mailSender,
                            EmailTemplateService emailTemplateService,
                            @Value("${app.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.emailTemplateService = emailTemplateService;
        this.fromAddress = fromAddress;
    }

    // Sends the password-reset OTP email and reports delivery failures to the caller.
    @Override
    public void sendPasswordResetOtp(String email, String otp) {
        send(email, emailTemplateService.passwordResetSubject(), emailTemplateService.passwordResetBody(otp));
    }

    // Sends a post-registration notification without changing registration verification behavior.
    @Override
    public void sendRegistrationNotification(String email) {
        send(email, emailTemplateService.registrationSubject(), emailTemplateService.registrationBody());
    }

    // Sends one plain-text email and converts transport errors to a safe application exception.
    private void send(String email, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(body);
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new EmailDeliveryException("Email delivery failed", exception);
        }
    }
}
