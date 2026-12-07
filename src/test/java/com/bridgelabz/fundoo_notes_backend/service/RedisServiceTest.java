package com.bridgelabz.fundoo_notes_backend.service;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Redis service contract for key-value operations.
 * Verifies permanent and expiring writes, retrieval, and deletion signatures.
 */
class RedisServiceTest {
    // Confirms the service declares permanent writes.
    @Test void declaresPermanentSet() { assertDoesNotThrow(() -> RedisService.class.getMethod("set", String.class, Object.class)); }
    // Confirms the service declares expiring writes.
    @Test void declaresTtlSet() { assertDoesNotThrow(() -> RedisService.class.getMethod("set", String.class, Object.class, Duration.class)); }
    // Confirms retrieval returns an arbitrary stored value.
    @Test void getReturnsObject() throws NoSuchMethodException { assertEquals(Object.class, RedisService.class.getMethod("get", String.class).getReturnType()); }
    // Confirms deletion reports whether the key existed.
    @Test void deleteReturnsBoolean() throws NoSuchMethodException { assertEquals(boolean.class, RedisService.class.getMethod("delete", String.class).getReturnType()); }
    // Confirms the expiring write accepts a duration.
    @Test void ttlSetAcceptsDuration() throws NoSuchMethodException { assertArrayEquals(new Class<?>[]{String.class, Object.class, Duration.class}, ttlSetMethod().getParameterTypes()); }
    // Locates the expiring write operation.
    private Method ttlSetMethod() throws NoSuchMethodException { return RedisService.class.getMethod("set", String.class, Object.class, Duration.class); }
}
