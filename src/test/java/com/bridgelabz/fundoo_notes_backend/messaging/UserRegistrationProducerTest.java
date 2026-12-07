package com.bridgelabz.fundoo_notes_backend.messaging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests producer registration and dispatch to the configured JMS queue.
 * Ensures the event payload is forwarded unchanged for asynchronous handling.
 */
class UserRegistrationProducerTest {
    private JmsTemplate jmsTemplate;
    private UserRegistrationProducer producer;
    // Creates a producer backed by a JMS template mock.
    @BeforeEach void setUp() { jmsTemplate = mock(JmsTemplate.class); producer = new UserRegistrationProducer(jmsTemplate); }
    // Confirms the producer is a Spring service.
    @Test void classHasServiceAnnotation() { assertNotNull(UserRegistrationProducer.class.getAnnotation(Service.class)); }
    // Confirms the publishing method accepts a registration event.
    @Test void publishMethodAcceptsRegistrationEvent() throws NoSuchMethodException { assertArrayEquals(new Class<?>[]{UserRegistrationEvent.class}, publishMethod().getParameterTypes()); }
    // Confirms the publishing method returns no value.
    @Test void publishMethodReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, publishMethod().getReturnType()); }
    // Confirms event publication targets the registration queue.
    @Test void publishesEventToRegistrationQueue() { var event = new UserRegistrationEvent("asha@example.com"); producer.publishRegistration(event); verify(jmsTemplate).convertAndSend("user.registration.queue", event); }
    // Confirms the exact event instance is sent without transformation.
    @Test void sendsOriginalEventObject() { var event = new UserRegistrationEvent("asha@example.com"); producer.publishRegistration(event); verify(jmsTemplate).convertAndSend(anyString(), same(event)); }
    // Locates the producer's public message publishing method.
    private Method publishMethod() throws NoSuchMethodException { return UserRegistrationProducer.class.getMethod("publishRegistration", UserRegistrationEvent.class); }
}
