package com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests note event listener registration and queue subscription metadata.
 * Verifies the consumer accepts note-created events from the notes queue.
 */
class NoteCreatedListenerTest {
    // Confirms the listener is registered as a Spring component.
    @Test void classHasComponentAnnotation() { assertNotNull(NoteCreatedListener.class.getAnnotation(Component.class)); }
    // Confirms the event handler subscribes to the configured notes queue.
    @Test void handlerListensToNotesQueue() throws NoSuchMethodException { assertArrayEquals(new String[]{RabbitMQConfig.QUEUE_NAME}, handler().getAnnotation(RabbitListener.class).queues()); }
    // Confirms the handler accepts a note-created event.
    @Test void handlerAcceptsNoteCreatedEvent() throws NoSuchMethodException { assertArrayEquals(new Class<?>[]{NoteCreatedEvent.class}, handler().getParameterTypes()); }
    // Confirms the handler returns no value.
    @Test void handlerReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, handler().getReturnType()); }
    // Confirms a note-created event can be handled without an exception.
    @Test void handlesNoteCreatedEvent() { assertDoesNotThrow(() -> new NoteCreatedListener().handleNoteCreated(new NoteCreatedEvent(3L, 7L))); }
    // Locates the listener's event handling method.
    private Method handler() throws NoSuchMethodException { return NoteCreatedListener.class.getMethod("handleNoteCreated", NoteCreatedEvent.class); }
}
