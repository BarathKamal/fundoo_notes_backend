package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.service.RedisService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Implements Redis key-value operations through a configured RedisTemplate.
 * Supports permanent values and values with optional expiration durations.
 */

// UC17: Token and OTP Caching
// UC15: Redis Integration
@Service
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    // Injects the RedisTemplate used for value operations.
    public RedisServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Stores a value permanently under the supplied key.
    @Override
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    // Stores a value under the supplied key for the requested duration.
    @Override
    public void set(String key, Object value, Duration ttl) {
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    // Retrieves a value by key, or returns null when the key is absent.
    @Override
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // Deletes a key and reports whether a value existed.
    @Override
    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }
}
