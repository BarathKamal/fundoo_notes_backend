package com.bridgelabz.fundoo_notes_backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carries a key, value, and optional TTL for Redis integration testing.
 * It is used only by the dedicated UC15 Redis test controller.
 */

// UC15: Redis Integration
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RedisTestRequestDto {

    private String key;
    private Object value;
    private Long ttlSeconds;
}
