package com.bridgelabz.fundoo_notes_backend.config;

import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

import java.nio.ByteBuffer;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

/**
 * Verifies note cache configurations deserialize collections and individual notes correctly.
 * Cache values are round-tripped in memory without requiring a running Redis server.
 */

class RedisConfigTest {

    // Verifies the list and single-note caches preserve their declared value shapes.
    @Test
    void configuresTypedCachesForNoteListsAndSingleNotes() {
        RedisConnectionFactory connectionFactory = mock(RedisConnectionFactory.class);
        ObjectMapper objectMapper = new ObjectMapper();
        RedisCacheManager cacheManager = new RedisConfig().cacheManager(connectionFactory, objectMapper);
        cacheManager.afterPropertiesSet();
        NoteResponseDto note = new NoteResponseDto(9L, "Title", "Description", false, false, false);

        RedisCache listCache = assertInstanceOf(RedisCache.class, cacheManager.getCache("notesByUser"));
        RedisCache singleNoteCache = assertInstanceOf(RedisCache.class, cacheManager.getCache("noteById"));

        RedisCacheConfiguration listConfiguration = listCache.getCacheConfiguration();
        ByteBuffer serializedList = listConfiguration.getValueSerializationPair().write(List.of(note));
        Object restoredList = listConfiguration.getValueSerializationPair().read(serializedList);
        assertInstanceOf(List.class, restoredList);
        assertInstanceOf(NoteResponseDto.class, ((List<?>) restoredList).getFirst());
        assertEquals(9L, ((NoteResponseDto) ((List<?>) restoredList).getFirst()).getId());

        RedisCacheConfiguration noteConfiguration = singleNoteCache.getCacheConfiguration();
        ByteBuffer serializedNote = noteConfiguration.getValueSerializationPair().write(note);
        Object restoredNote = noteConfiguration.getValueSerializationPair().read(serializedNote);
        assertInstanceOf(NoteResponseDto.class, restoredNote);
        assertEquals(9L, ((NoteResponseDto) restoredNote).getId());
    }

    // Confirms Redis configuration enables Spring's cache annotations.
    @Test void enablesCaching() { assertNotNull(RedisConfig.class.getAnnotation(EnableCaching.class)); }

    // Confirms Redis configuration is registered as a configuration class.
    @Test void isSpringConfiguration() { assertNotNull(RedisConfig.class.getAnnotation(Configuration.class)); }

    // Creates an initialized cache with its serialization configuration.
    @Test void initializesNoteCacheConfiguration() {
        var manager=new RedisConfig().cacheManager(mock(RedisConnectionFactory.class),new ObjectMapper());
        manager.afterPropertiesSet();
        RedisCache cache=assertInstanceOf(RedisCache.class,manager.getCache("noteById"));
        assertNotNull(cache.getCacheConfiguration());
    }

    // Creates Redis templates with string key serialization.
    @Test void configuresStringKeySerializer() {
        RedisTemplate<String,Object> template=new RedisConfig().redisTemplate(mock(RedisConnectionFactory.class),new ObjectMapper());
        assertInstanceOf(StringRedisSerializer.class,template.getKeySerializer());
    }

    // Creates Redis templates with a JSON-compatible value serializer.
    @Test void configuresValueSerializer() {
        RedisTemplate<String,Object> template=new RedisConfig().redisTemplate(mock(RedisConnectionFactory.class),new ObjectMapper());
        assertNotNull(template.getValueSerializer());
    }
}
