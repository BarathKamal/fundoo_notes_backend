package com.bridgelabz.fundoo_notes_backend.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.jms.core.JmsTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Verifies registration notifications use a text JMS payload.
 * This avoids requiring trusted Java object deserialization at the broker.
 */

// UC23: SMTP and Mailpit Integration
class UserRegistrationProducerTest {

    // Verifies the producer publishes the recipient address as queue text.
    @Test
    void publishesRegistrationAddressAsText() {
        JmsTemplate jmsTemplate = mock(JmsTemplate.class);
        UserRegistrationProducer producer = new UserRegistrationProducer(jmsTemplate);

        producer.publishRegistration("new-user@example.com");

        verify(jmsTemplate).convertAndSend("user.registration.queue", "new-user@example.com");
    }
}
