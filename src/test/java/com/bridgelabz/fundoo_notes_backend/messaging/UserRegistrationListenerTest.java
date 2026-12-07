package com.bridgelabz.fundoo_notes_backend.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests registration listener component and its JMS subscription contract.
 * Verifies registration events are accepted from the configured queue.
 */
class UserRegistrationListenerTest {
    // Confirms the listener is registered as a Spring component.
    @Test void classHasComponentAnnotation() { assertNotNull(UserRegistrationListener.class.getAnnotation(Component.class)); }
    // Confirms the handler subscribes to the registration queue.
    @Test void handlerListensToRegistrationQueue() throws NoSuchMethodException { assertEquals("user.registration.queue", handler().getAnnotation(JmsListener.class).destination()); }
    // Confirms the handler accepts a registration event payload.
    @Test void handlerAcceptsRegistrationEvent() throws NoSuchMethodException { assertArrayEquals(new Class<?>[]{UserRegistrationEvent.class}, handler().getParameterTypes()); }
    // Confirms the event handler returns no value.
    @Test void handlerReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, handler().getReturnType()); }
    // Confirms a registration event can be handled without an exception.
    @Test void handlesRegistrationEvent() { assertDoesNotThrow(() -> new UserRegistrationListener().handleRegistration(new UserRegistrationEvent("asha@example.com"))); }
    // Locates the public registration event handler method.
    private Method handler() throws NoSuchMethodException { return UserRegistrationListener.class.getMethod("handleRegistration", UserRegistrationEvent.class); }
}
