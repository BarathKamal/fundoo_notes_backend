package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.RedisTestRequestDto;
import com.bridgelabz.fundoo_notes_backend.service.RedisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/**
 * Provides small REST endpoints for manually testing Redis set, get, and delete operations.
 * The endpoints expose only caller-supplied test keys and values, not Redis internals.
 */

// UC15: Redis Integration
@RestController
@RequestMapping("/api/redis-test")
public class RedisTestController {

    private final RedisService redisService;

    // Injects the Redis service used by the test endpoints.
    public RedisTestController(RedisService redisService) {
        this.redisService = redisService;
    }

    // Stores a test value with an optional TTL and returns HTTP 200.
    @PostMapping
    public ResponseEntity<String> setValue(@RequestBody RedisTestRequestDto request) {
        if (request.getKey() == null || request.getKey().isBlank()) {
            return ResponseEntity.badRequest().body("Key is required");
        }

        if (request.getTtlSeconds() != null && request.getTtlSeconds() > 0) {
            redisService.set(request.getKey(), request.getValue(), Duration.ofSeconds(request.getTtlSeconds()));
        } else {
            redisService.set(request.getKey(), request.getValue());
        }
        return ResponseEntity.ok("Redis value stored");
    }

    // Retrieves a test value by key or returns HTTP 404 when absent.
    @GetMapping("/{key}")
    public ResponseEntity<Object> getValue(@PathVariable String key) {
        Object value = redisService.get(key);
        return value == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(value);
    }

    // Deletes a test key and returns HTTP 204 when the key was absent or deleted.
    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deleteValue(@PathVariable String key) {
        redisService.delete(key);
        return ResponseEntity.noContent().build();
    }
}
