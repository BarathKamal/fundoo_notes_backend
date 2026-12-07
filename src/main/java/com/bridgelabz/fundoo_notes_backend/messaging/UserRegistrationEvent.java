package com.bridgelabz.fundoo_notes_backend.messaging;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Represents internal registration notification data before queue publication.
 * The JMS queue transports the recipient email as text to avoid object deserialization.
 */

// UC13: Implement JMS-Based Asynchronous Messaging
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private String email;
}
