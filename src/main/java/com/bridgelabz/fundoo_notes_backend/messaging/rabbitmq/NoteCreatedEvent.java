package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents an event published after a note is successfully persisted.
 * Contains only the note identifier and its owning user identifier.
 */

// UC14: Implement RabbitMQ-Based Asynchronous Messaging
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteCreatedEvent {

    private Long noteId;
    private Long userId;
}
