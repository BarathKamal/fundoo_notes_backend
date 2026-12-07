package com.bridgelabz.fundoo_notes_backend.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes successful user registration events to the registration JMS queue.
 * Uses Spring's configured JmsTemplate and does not handle email delivery.
 */

// UC13: Implement JMS-Based Asynchronous Messaging
@Service
public class UserRegistrationProducer {

    private static final Logger log = LoggerFactory.getLogger(UserRegistrationProducer.class);
    private static final String REGISTRATION_QUEUE = "user.registration.queue";

    private final JmsTemplate jmsTemplate;

    // Injects the JMS template configured from application properties.
    public UserRegistrationProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    // Publishes the email address as a text message to avoid Java object deserialization on the broker.
    public void publishRegistration(String email) {
        jmsTemplate.convertAndSend(REGISTRATION_QUEUE, email);
        log.info("Published registration message for user registration event");
    }
}
