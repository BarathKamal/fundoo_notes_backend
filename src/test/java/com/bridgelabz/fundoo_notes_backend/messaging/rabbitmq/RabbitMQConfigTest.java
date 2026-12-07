package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Configuration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Tests RabbitMQ topology and JSON message conversion configuration.
 * Verifies the durable queue, direct exchange, binding, and template wiring.
 */
class RabbitMQConfigTest {
    private final RabbitMQConfig config = new RabbitMQConfig();
    // Confirms the class is registered as Spring configuration.
    @Test void classHasConfigurationAnnotation() { assertNotNull(RabbitMQConfig.class.getAnnotation(Configuration.class)); }
    // Confirms the configured queue is durable and correctly named.
    @Test void queueIsDurableAndNamed() { Queue queue = config.notesQueue(); assertAll(() -> assertEquals(RabbitMQConfig.QUEUE_NAME, queue.getName()), () -> assertTrue(queue.isDurable())); }
    // Confirms the configured message converter writes JSON messages.
    @Test void messageConverterIsJacksonJson() { assertInstanceOf(Jackson2JsonMessageConverter.class, config.jsonMessageConverter()); }
    // Confirms the configured exchange is direct and correctly named.
    @Test void exchangeIsDirectAndNamed() { DirectExchange exchange = config.notesExchange(); assertAll(() -> assertEquals(RabbitMQConfig.EXCHANGE_NAME, exchange.getName()), () -> assertTrue(exchange.isDurable())); }
    // Confirms the queue binding uses the configured exchange and routing key.
    @Test void bindingUsesExpectedExchangeAndRoute() { Binding binding = config.notesBinding(config.notesQueue(), config.notesExchange()); assertAll(() -> assertEquals(RabbitMQConfig.EXCHANGE_NAME, binding.getExchange()), () -> assertEquals(RabbitMQConfig.ROUTING_KEY, binding.getRoutingKey()), () -> assertEquals(RabbitMQConfig.QUEUE_NAME, binding.getDestination())); }
    // Confirms RabbitTemplate uses the provided JSON converter.
    @Test void rabbitTemplateUsesProvidedConverter() { MessageConverter converter = config.jsonMessageConverter(); RabbitTemplate template = config.rabbitTemplate(mock(ConnectionFactory.class), converter); assertSame(converter, template.getMessageConverter()); }
}
