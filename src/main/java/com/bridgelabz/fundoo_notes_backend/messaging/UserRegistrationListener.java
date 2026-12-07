package com.bridgelabz.fundoo_notes_backend.messaging;

import com.bridgelabz.fundoo_notes_backend.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * Consumes user registration events from the ActiveMQ registration queue.
 * Sends a registration notification for messages published after account creation.
 */

// UC23: SMTP and Mailpit Integration
// UC13: Implement JMS-Based Asynchronous Messaging
@Component
public class UserRegistrationListener {

    private static final Logger log = LoggerFactory.getLogger(UserRegistrationListener.class);
    private final EmailService emailService;

    // Injects the email service used to send registration notifications.
    public UserRegistrationListener(EmailService emailService) {
        this.emailService = emailService;
    }

    // Receives the registration email address and sends its notification.
    @JmsListener(destination = "user.registration.queue")
    public void handleRegistration(String email) {
        emailService.sendRegistrationNotification(email);
        log.info("Registration notification email sent");
    }
}
