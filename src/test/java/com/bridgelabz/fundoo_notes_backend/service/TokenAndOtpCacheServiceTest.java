package com.bridgelabz.fundoo_notes_backend.service;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the token and OTP cache service contract signatures.
 * Ensures token metadata, blacklist, and OTP operations are exposed.
 */
class TokenAndOtpCacheServiceTest {
    // Confirms token metadata storage accepts a token, user, and TTL.
    @Test void declaresTokenMetadataStorage() { assertDoesNotThrow(() -> TokenAndOtpCacheService.class.getMethod("storeTokenMetadata", String.class, Long.class, Duration.class)); }
    // Confirms blacklist storage accepts a token and TTL.
    @Test void declaresBlacklistStorage() { assertDoesNotThrow(() -> TokenAndOtpCacheService.class.getMethod("blacklistToken", String.class, Duration.class)); }
    // Confirms blacklist checks return a boolean.
    @Test void blacklistCheckReturnsBoolean() throws NoSuchMethodException { assertEquals(boolean.class, TokenAndOtpCacheService.class.getMethod("isBlacklisted", String.class).getReturnType()); }
    // Confirms OTP storage and retrieval use string values.
    @Test void otpStorageAndLookupUseStrings() throws NoSuchMethodException { assertAll(() -> assertEquals(void.class, TokenAndOtpCacheService.class.getMethod("storeOtp", String.class, String.class).getReturnType()), () -> assertEquals(String.class, TokenAndOtpCacheService.class.getMethod("getOtp", String.class).getReturnType())); }
    // Confirms OTP validation and deletion return boolean results.
    @Test void otpValidationAndDeletionReturnBoolean() throws NoSuchMethodException { assertAll(() -> assertEquals(boolean.class, TokenAndOtpCacheService.class.getMethod("validateOtp", String.class, String.class).getReturnType()), () -> assertEquals(boolean.class, TokenAndOtpCacheService.class.getMethod("deleteOtp", String.class).getReturnType())); }
}
