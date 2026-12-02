package com.bridgelabz.fundoo_notes_backend.service;

import java.time.Duration;

/**
 * Defines Redis operations for storing, retrieving, and deleting application values.
 * Keeps Redis access separate from user and note business services.
 */

// UC17: Token and OTP Caching
// UC15: Redis Integration
public interface RedisService {

    // Stores a value permanently under the supplied key.
    void set(String key, Object value);

    // Stores a value under the supplied key for the requested duration.
    void set(String key, Object value, Duration ttl);

    // Retrieves a value by key, or returns null when the key is absent.
    Object get(String key);

    // Deletes a key and reports whether a value existed.
    boolean delete(String key);
}
