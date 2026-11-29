package com.bridgelabz.fundoo_notes_backend.messaging;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Represents the registration information sent through the asynchronous JMS queue.
 * Contains only the email address needed for downstream verification notification.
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
