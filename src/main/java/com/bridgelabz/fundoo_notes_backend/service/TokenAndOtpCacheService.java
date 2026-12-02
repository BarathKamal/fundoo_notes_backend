package com.bridgelabz.fundoo_notes_backend.service;

import java.time.Duration;

/**
 * Defines Redis operations for JWT metadata, JWT blacklisting, and password-reset OTPs.
 * Centralizes key construction and expiry policies without exposing raw tokens or OTP values.
 */

// UC17: Token and OTP Caching
public interface TokenAndOtpCacheService {

    // Stores token metadata for the remaining lifetime of the JWT.
    void storeTokenMetadata(String token, Long userId, Duration ttl);

    // Blacklists a token for the remaining lifetime of the JWT.
    void blacklistToken(String token, Duration ttl);

    // Checks whether a token identifier is blacklisted.
    boolean isBlacklisted(String token);

    // Stores an OTP against an email hash for ten minutes.
    void storeOtp(String email, String otp);

    // Retrieves an OTP for an email hash.
    String getOtp(String email);

    // Validates a supplied OTP against the Redis-cached value.
    boolean validateOtp(String email, String otp);

    // Deletes the OTP for an email hash.
    boolean deleteOtp(String email);
}
