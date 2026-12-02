package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes note-created events to the configured RabbitMQ direct exchange.
 * Uses the note-created routing key and performs no notification delivery.
 */

// UC14: Implement RabbitMQ-Based Asynchronous Messaging
@Service
public class NoteCreatedProducer {

    private static final Logger log = LoggerFactory.getLogger(NoteCreatedProducer.class);

    private final RabbitTemplate rabbitTemplate;

    // Injects the RabbitTemplate configured from application properties.
    public NoteCreatedProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // Publishes a note-created event to the notes exchange.
    public void publishNoteCreated(NoteCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                event
        );
        log.info("Published note-created event for note ID {} and user ID {}",
                event.getNoteId(), event.getUserId());
    }
}
