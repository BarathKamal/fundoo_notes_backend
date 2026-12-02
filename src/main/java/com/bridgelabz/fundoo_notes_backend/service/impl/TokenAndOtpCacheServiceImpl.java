package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.service.RedisService;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Implements Redis storage for JWT metadata, JWT blacklist identifiers, and OTP values.
 * Uses SHA-256 identifiers so raw tokens and email addresses are not stored as Redis keys.
 */

// UC17: Token and OTP Caching
@Service
public class TokenAndOtpCacheServiceImpl implements TokenAndOtpCacheService {

    private static final Duration OTP_TTL = Duration.ofMinutes(10);

    private final RedisService redisService;

    // Injects the existing Redis key-value service.
    public TokenAndOtpCacheServiceImpl(RedisService redisService) {
        this.redisService = redisService;
    }

    // Stores token metadata under a SHA-256 token identifier with the remaining JWT lifetime.
    @Override
    public void storeTokenMetadata(String token, Long userId, Duration ttl) {
        String key = "auth:token:" + hash(token);
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", userId);
        metadata.put("invalidated", false);
        redisService.set(key, metadata, ttl);
    }

    // Stores a token identifier in the blacklist with the remaining JWT lifetime.
    @Override
    public void blacklistToken(String token, Duration ttl) {
        if (!ttl.isZero() && !ttl.isNegative()) {
            redisService.set("auth:blacklist:" + hash(token), true, ttl);
        }
    }

    // Checks whether the SHA-256 token identifier exists in the Redis blacklist.
    @Override
    public boolean isBlacklisted(String token) {
        Object value = redisService.get("auth:blacklist:" + hash(token));
        return Boolean.TRUE.equals(value);
    }

    // Stores an OTP under a SHA-256 email identifier with a ten-minute TTL.
    @Override
    public void storeOtp(String email, String otp) {
        redisService.set("auth:otp:" + hash(email.toLowerCase()), otp, OTP_TTL);
    }

    // Retrieves the OTP for an email identifier.
    @Override
    public String getOtp(String email) {
        Object value = redisService.get("auth:otp:" + hash(email.toLowerCase()));
        return value == null ? null : String.valueOf(value);
    }

    // Validates a supplied OTP against the Redis-cached value.
    @Override
    public boolean validateOtp(String email, String otp) {
        String cachedOtp = getOtp(email);
        return cachedOtp != null && cachedOtp.equals(otp);
    }

    // Deletes the OTP for an email identifier.
    @Override
    public boolean deleteOtp(String email) {
        return redisService.delete("auth:otp:" + hash(email.toLowerCase()));
    }

    // Creates a SHA-256 hexadecimal identifier without exposing raw tokens or emails.
    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable");
        }
    }
}
