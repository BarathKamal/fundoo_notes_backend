package com.bridgelabz.fundoo_notes_backend.exception;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests error response construction and mutable field accessors.
 * Ensures message, status, and timestamp are represented consistently.
 */
class ErrorResponseTest {
    // Confirms the all-arguments constructor stores all response values.
    @Test void constructorStoresEveryField() { LocalDateTime time = LocalDateTime.now(); var response = new ErrorResponse("bad request", 400, time); assertAll(() -> assertEquals("bad request", response.getMessage()), () -> assertEquals(400, response.getStatusCode()), () -> assertEquals(time, response.getTimestamp())); }
    // Confirms the message setter updates the response message.
    @Test void messageAccessorRoundTripsValue() { var response = new ErrorResponse("before", 400, LocalDateTime.now()); response.setMessage("after"); assertEquals("after", response.getMessage()); }
    // Confirms the status setter updates the response status.
    @Test void statusAccessorRoundTripsValue() { var response = new ErrorResponse("bad", 400, LocalDateTime.now()); response.setStatusCode(404); assertEquals(404, response.getStatusCode()); }
    // Confirms the timestamp setter updates the response timestamp.
    @Test void timestampAccessorRoundTripsValue() { LocalDateTime time = LocalDateTime.now(); var response = new ErrorResponse("bad", 400, time); response.setTimestamp(time); assertEquals(time, response.getTimestamp()); }
    // Confirms a response can carry a client error status.
    @Test void storesClientErrorStatus() { assertEquals(409, new ErrorResponse("duplicate", 409, LocalDateTime.now()).getStatusCode()); }
    // Confirms a response can carry its creation timestamp.
    @Test void storesTimestamp() { LocalDateTime time = LocalDateTime.now(); assertSame(time, new ErrorResponse("bad", 400, time).getTimestamp()); }
}
