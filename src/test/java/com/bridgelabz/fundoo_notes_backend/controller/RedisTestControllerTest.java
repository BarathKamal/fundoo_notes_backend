package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.RedisTestRequestDto;
import com.bridgelabz.fundoo_notes_backend.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests Redis test endpoint status, value handling, and service delegation.
 * Covers invalid keys, optional expiration, reads, and deletion responses.
 */
class RedisTestControllerTest {
    private RedisService service;
    private RedisTestController controller;
    // Creates the controller with an isolated Redis service mock.
    @BeforeEach void setUp() { service = mock(RedisService.class); controller = new RedisTestController(service); }
    // Confirms a blank key is rejected with HTTP 400.
    @Test void rejectsBlankKey() { var response = controller.setValue(new RedisTestRequestDto(" ", "v", null)); assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()); verifyNoInteractions(service); }
    // Confirms a valid key is stored and returns HTTP 200.
    @Test void setWithoutTtlReturnsOk() { var response = controller.setValue(new RedisTestRequestDto("k", "v", null)); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertEquals("Redis value stored", response.getBody())); verify(service).set("k", "v"); }
    // Confirms a positive TTL is converted to a duration for Redis.
    @Test void setWithPositiveTtlUsesDuration() { controller.setValue(new RedisTestRequestDto("k", "v", 30L)); verify(service).set("k", "v", Duration.ofSeconds(30)); }
    // Confirms a missing key returns HTTP 404.
    @Test void getMissingValueReturnsNotFound() { when(service.get("k")).thenReturn(null); assertEquals(HttpStatus.NOT_FOUND, controller.getValue("k").getStatusCode()); }
    // Confirms a found value returns HTTP 200 and the value.
    @Test void getExistingValueReturnsBody() { when(service.get("k")).thenReturn("v"); var response = controller.getValue("k"); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertEquals("v", response.getBody())); }
    // Confirms deletion responds with HTTP 204 and delegates the key.
    @Test void deleteReturnsNoContent() { assertEquals(HttpStatus.NO_CONTENT, controller.deleteValue("k").getStatusCode()); verify(service).delete("k"); }
}
