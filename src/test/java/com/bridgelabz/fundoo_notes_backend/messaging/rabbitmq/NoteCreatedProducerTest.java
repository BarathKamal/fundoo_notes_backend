package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests note event producer registration and RabbitMQ dispatch details.
 * Ensures events go to the configured exchange and routing key unchanged.
 */
class NoteCreatedProducerTest {
    private RabbitTemplate template;
    private NoteCreatedProducer producer;
    // Creates a producer backed by a RabbitTemplate mock.
    @BeforeEach void setUp() { template = mock(RabbitTemplate.class); producer = new NoteCreatedProducer(template); }
    // Confirms the producer is registered as a Spring service.
    @Test void classHasServiceAnnotation() { assertNotNull(NoteCreatedProducer.class.getAnnotation(Service.class)); }
    // Confirms the publishing method returns no value.
    @Test void publishMethodReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, NoteCreatedProducer.class.getMethod("publishNoteCreated", NoteCreatedEvent.class).getReturnType()); }
    // Confirms the publishing method accepts a note event.
    @Test void publishMethodAcceptsNoteEvent() { assertDoesNotThrow(() -> NoteCreatedProducer.class.getMethod("publishNoteCreated", NoteCreatedEvent.class)); }
    // Confirms events are routed to the configured exchange and key.
    @Test void publishesToConfiguredExchangeAndRoute() { var event = new NoteCreatedEvent(3L, 7L); producer.publishNoteCreated(event); verify(template).convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, event); }
    // Confirms the producer sends the original event object.
    @Test void sendsOriginalEventObject() { var event = new NoteCreatedEvent(3L, 7L); producer.publishNoteCreated(event); verify(template).convertAndSend(anyString(), anyString(), same(event)); }
}
