package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests safe email delivery exception message and cause retention.
 * Covers runtime type, SMTP cause, and nullable cause behavior.
 */
class EmailDeliveryExceptionTest {
    // Preserves the public diagnostic message.
    @Test void preservesMessage() { assertEquals("delivery failed",new EmailDeliveryException("delivery failed",new RuntimeException()).getMessage()); }
    // Preserves the original SMTP exception as the cause.
    @Test void preservesCause() { Throwable cause=new IllegalStateException("smtp"); assertSame(cause,new EmailDeliveryException("failed",cause).getCause()); }
    // Remains an unchecked exception for service failure propagation.
    @Test void isRuntimeException() { assertTrue(new EmailDeliveryException("failed",null) instanceof RuntimeException); }
    // Allows a missing cause when transport details are unavailable.
    @Test void acceptsNullCause() { assertNull(new EmailDeliveryException("failed",null).getCause()); }
    // Keeps a transport cause message available for internal diagnostics.
    @Test void retainsCauseMessage() { var exception=new EmailDeliveryException("failed",new RuntimeException("connection refused")); assertEquals("connection refused",exception.getCause().getMessage()); }
}
