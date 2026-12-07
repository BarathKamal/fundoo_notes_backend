package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests Redis key construction and TTL handling for token and OTP caches.
 * Covers metadata, blacklisting, case-insensitive email keys, and OTP checks.
 */
class TokenAndOtpCacheServiceImplTest {
    private RedisService redis;
    private TokenAndOtpCacheServiceImpl service;
    // Creates the cache service with a Redis service mock.
    @BeforeEach void setUp() { redis = mock(RedisService.class); service = new TokenAndOtpCacheServiceImpl(redis); }
    // Confirms metadata uses a hashed token key and includes the user ID.
    @Test void storesTokenMetadataUnderHashedKey() { service.storeTokenMetadata("raw-token", 7L, Duration.ofMinutes(1)); verify(redis).set(argThat(key -> key.startsWith("auth:token:") && !key.contains("raw-token")), argThat(value -> value instanceof Map<?, ?> map && Long.valueOf(7L).equals(map.get("userId")) && Boolean.FALSE.equals(map.get("invalidated"))), eq(Duration.ofMinutes(1))); }
    // Confirms blacklisting writes only for positive TTLs.
    @Test void blacklistStoresPositiveTtlAndSkipsExpiredTokens() { service.blacklistToken("raw-token", Duration.ofSeconds(9)); service.blacklistToken("expired", Duration.ZERO); verify(redis).set(argThat(key -> key.startsWith("auth:blacklist:") && !key.contains("raw-token")), eq(true), eq(Duration.ofSeconds(9))); verifyNoMoreInteractions(redis); }
    // Confirms blacklist lookup checks for the Boolean true value.
    @Test void isBlacklistedReturnsTrueOnlyForTrueValue() { when(redis.get(anyString())).thenReturn(true, "true"); assertAll(() -> assertTrue(service.isBlacklisted("token")), () -> assertFalse(service.isBlacklisted("token"))); }
    // Confirms OTP storage normalizes email and applies a ten-minute TTL.
    @Test void storesOtpWithNormalizedEmailAndTenMinuteTtl() { service.storeOtp("Asha@Example.com", "123456"); verify(redis).set(argThat(key -> key.startsWith("auth:otp:") && !key.contains("Asha@Example.com")), eq("123456"), eq(Duration.ofMinutes(10))); }
    // Confirms OTP lookup stringifies a cached value and preserves missing values.
    @Test void getOtpReturnsStringOrNull() { when(redis.get(anyString())).thenReturn(123456, null); assertAll(() -> assertEquals("123456", service.getOtp("asha@example.com")), () -> assertNull(service.getOtp("asha@example.com"))); }
    // Confirms OTP validation requires the exact cached code.
    @Test void validateOtpChecksExactValue() { when(redis.get(anyString())).thenReturn("123456"); assertAll(() -> assertTrue(service.validateOtp("asha@example.com", "123456")), () -> assertFalse(service.validateOtp("asha@example.com", "000000"))); }
    // Confirms OTP deletion returns the Redis deletion result.
    @Test void deleteOtpReturnsRedisResult() { when(redis.delete(anyString())).thenReturn(true); assertTrue(service.deleteOtp("Asha@example.com")); verify(redis).delete(argThat(key -> key.startsWith("auth:otp:") && !key.contains("Asha"))); }
}
