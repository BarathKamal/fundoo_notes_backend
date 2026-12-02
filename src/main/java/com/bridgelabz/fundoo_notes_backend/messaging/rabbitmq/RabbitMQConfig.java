package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the RabbitMQ exchange, durable queue, and note-created routing binding.
 * Keeps note messaging topology separate from ActiveMQ JMS configuration.
 */

// UC14: Implement RabbitMQ-Based Asynchronous Messaging
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "notes.exchange";
    public static final String QUEUE_NAME = "notes.queue";
    public static final String ROUTING_KEY = "note.created";

    // Creates the durable queue that receives note-created events.
    @Bean
    public Queue notesQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    // Creates the JSON converter used by the producer and listener.
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // Configures RabbitTemplate to serialize note-created events as JSON.
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }

    // Creates the direct exchange used to route note-created events.
    @Bean
    public DirectExchange notesExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    // Binds the durable queue to the exchange using the note-created routing key.
    @Bean
    public Binding notesBinding(Queue notesQueue, DirectExchange notesExchange) {
        return BindingBuilder.bind(notesQueue).to(notesExchange).with(ROUTING_KEY);
    }
}
