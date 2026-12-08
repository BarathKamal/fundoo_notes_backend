package com.bridgelabz.fundoo_notes_backend.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.jms.core.JmsTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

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

    // Publishes a second recipient without changing the queue destination.
    @Test void publishesEachRecipientToRegistrationQueue() {
        JmsTemplate template=mock(JmsTemplate.class); UserRegistrationProducer producer=new UserRegistrationProducer(template);
        producer.publishRegistration("second@example.com");
        verify(template).convertAndSend("user.registration.queue","second@example.com");
    }

    // Publishes the exact address without altering its case.
    @Test void preservesRecipientText() {
        JmsTemplate template=mock(JmsTemplate.class); new UserRegistrationProducer(template).publishRegistration("User@Example.com");
        verify(template).convertAndSend("user.registration.queue","User@Example.com");
    }

    // Delegates an empty address unchanged for downstream handling.
    @Test void forwardsEmptyAddressUnchanged() {
        JmsTemplate template=mock(JmsTemplate.class); new UserRegistrationProducer(template).publishRegistration("");
        verify(template).convertAndSend("user.registration.queue","");
    }

    // Publishes only once for a single registration request.
    @Test void publishesSingleQueueMessage() {
        JmsTemplate template=mock(JmsTemplate.class); new UserRegistrationProducer(template).publishRegistration("one@example.com");
        verify(template).convertAndSend("user.registration.queue","one@example.com"); verifyNoMoreInteractions(template);
    }

    // Confirms the producer uses the text conversion API rather than object payload conversion.
    @Test void usesTextMessageConversion() {
        JmsTemplate template=mock(JmsTemplate.class); new UserRegistrationProducer(template).publishRegistration("one@example.com");
        verify(template).convertAndSend("user.registration.queue","one@example.com");
    }
}
