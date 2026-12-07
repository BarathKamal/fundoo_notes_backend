package com.bridgelabz.fundoo_notes_backend.messaging;

import org.junit.jupiter.api.Test;
import java.io.Serializable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests registration event construction, email access, and serializability.
 * Ensures the JMS payload carries only the notification recipient address.
 */
class UserRegistrationEventTest {
    // Confirms the event has a no-argument constructor for message conversion.
    @Test void noArgumentConstructorCreatesEvent() { assertNotNull(new UserRegistrationEvent()); }
    // Confirms the all-arguments constructor stores the email.
    @Test void allArgumentsConstructorStoresEmail() { assertEquals("asha@example.com", new UserRegistrationEvent("asha@example.com").getEmail()); }
    // Confirms the email accessor preserves its value.
    @Test void emailAccessorRoundTripsValue() { var event = new UserRegistrationEvent(); event.setEmail("asha@example.com"); assertEquals("asha@example.com", event.getEmail()); }
    // Confirms the event can be serialized by JMS converters.
    @Test void eventIsSerializable() { assertInstanceOf(Serializable.class, new UserRegistrationEvent("asha@example.com")); }
    // Confirms the event declares a stable serialization version.
    @Test void declaresSerialVersionUid() { try { var field = UserRegistrationEvent.class.getDeclaredField("serialVersionUID"); field.setAccessible(true); assertEquals(1L, field.getLong(null)); } catch (ReflectiveOperationException exception) { fail(exception); } }
    // Confirms a newly constructed empty event has no recipient yet.
    @Test void noArgumentEventStartsWithoutEmail() { assertNull(new UserRegistrationEvent().getEmail()); }
}
