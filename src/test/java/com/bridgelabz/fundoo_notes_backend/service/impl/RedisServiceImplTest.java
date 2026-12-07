package com.bridgelabz.fundoo_notes_backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests Redis operations delegated to RedisTemplate and value operations.
 * Covers writes with and without TTL, reads, and delete result handling.
 */
class RedisServiceImplTest {
    private RedisTemplate<String, Object> template;
    private ValueOperations<String, Object> values;
    private RedisServiceImpl service;
    // Creates the service with mocked Redis template and value operations.
    @BeforeEach void setUp() { template = mock(RedisTemplate.class); values = mock(ValueOperations.class); when(template.opsForValue()).thenReturn(values); service = new RedisServiceImpl(template); }
    // Confirms the class is registered as a Spring service.
    @Test void classHasServiceAnnotation() { assertNotNull(RedisServiceImpl.class.getAnnotation(Service.class)); }
    // Confirms permanent writes delegate the exact key and value.
    @Test void setWithoutTtlDelegatesToValueOperations() { service.set("k", "v"); verify(values).set("k", "v"); }
    // Confirms expiring writes delegate the requested TTL.
    @Test void setWithTtlDelegatesDuration() { Duration ttl = Duration.ofMinutes(2); service.set("k", "v", ttl); verify(values).set("k", "v", ttl); }
    // Confirms reads return the value supplied by Redis.
    @Test void getReturnsStoredValue() { when(values.get("k")).thenReturn("v"); assertEquals("v", service.get("k")); }
    // Confirms deleting an existing key returns true.
    @Test void deleteReturnsTrueWhenKeyWasDeleted() { when(template.delete("k")).thenReturn(true); assertTrue(service.delete("k")); }
    // Confirms deleting an absent key returns false.
    @Test void deleteReturnsFalseWhenKeyWasAbsent() { when(template.delete("k")).thenReturn(null); assertFalse(service.delete("k")); }
}
