package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Redis request DTO construction and key, value, and TTL accessors.
 * Ensures optional expiration data is preserved for the test controller.
 */
class RedisTestRequestDtoTest {
    // Confirms the no-argument constructor creates an empty DTO.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new RedisTestRequestDto()); }
    // Confirms the all-arguments constructor assigns all request values.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new RedisTestRequestDto("k", "v", 30L); assertAll(() -> assertEquals("k", dto.getKey()), () -> assertEquals("v", dto.getValue()), () -> assertEquals(30L, dto.getTtlSeconds())); }
    // Confirms the key accessor preserves its value.
    @Test void keyAccessorRoundTripsValue() { var dto = new RedisTestRequestDto(); dto.setKey("k"); assertEquals("k", dto.getKey()); }
    // Confirms the value accessor preserves its value.
    @Test void valueAccessorRoundTripsValue() { var dto = new RedisTestRequestDto(); dto.setValue("v"); assertEquals("v", dto.getValue()); }
    // Confirms the TTL accessor preserves its value.
    @Test void ttlAccessorRoundTripsValue() { var dto = new RedisTestRequestDto(); dto.setTtlSeconds(30L); assertEquals(30L, dto.getTtlSeconds()); }
}
