package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes note-created events from the RabbitMQ notes queue.
 * Logs the event identifiers without implementing notification delivery.
 */

// UC14: Implement RabbitMQ-Based Asynchronous Messaging
@Component
public class NoteCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(NoteCreatedListener.class);

    // Receives a note-created event and logs its note and user identifiers.
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void handleNoteCreated(NoteCreatedEvent event) {
        log.info("Received note-created event for note ID {} and user ID {}",
                event.getNoteId(), event.getUserId());
    }
}
