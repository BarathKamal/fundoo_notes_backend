package com.bridgelabz.fundoo_notes_backend.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * Consumes user registration events from the ActiveMQ registration queue.
 * Logs that a verification email should be sent without performing delivery.
 */

// UC13: Implement JMS-Based Asynchronous Messaging
@Component
public class UserRegistrationListener {

    private static final Logger log = LoggerFactory.getLogger(UserRegistrationListener.class);

    // Receives a registration event and logs the verification-email notification.
    @JmsListener(destination = "user.registration.queue")
    public void handleRegistration(UserRegistrationEvent event) {
        log.info("Registration notification received; verification email should be sent");
    }
}
