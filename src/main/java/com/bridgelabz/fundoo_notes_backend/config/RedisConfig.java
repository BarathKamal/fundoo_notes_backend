package com.bridgelabz.fundoo_notes_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Configures Redis key and value serializers for Fundoo Notes data operations.
 * Uses string keys and JSON-safe object values through RedisTemplate.
 */

// UC16: Spring Caching
// UC15: Redis Integration
@Configuration
@EnableCaching
public class RedisConfig {

    // Creates a RedisTemplate with safe string-key and JSON-object serializers.
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory,
                                                       ObjectMapper objectMapper) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        StringRedisSerializer keySerializer = new StringRedisSerializer();
        RedisSerializer<Object> valueSerializer = new GenericJacksonJsonRedisSerializer(objectMapper);

        template.setKeySerializer(keySerializer);
        template.setHashKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashValueSerializer(valueSerializer);
        template.afterPropertiesSet();
        return template;
    }

    // Creates a Redis-backed Spring cache manager with safe JSON values and a 10-minute TTL.
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory,
                                         ObjectMapper objectMapper) {
        RedisCacheConfiguration baseConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()));

        RedisSerializer<List<NoteResponseDto>> noteListSerializer = new JacksonJsonRedisSerializer<>(
                objectMapper,
                objectMapper.getTypeFactory().constructCollectionType(List.class, NoteResponseDto.class)
        );
        RedisSerializer<NoteResponseDto> noteSerializer =
                new JacksonJsonRedisSerializer<>(objectMapper, NoteResponseDto.class);
        RedisCacheConfiguration defaultConfiguration = baseConfiguration.serializeValuesWith(
                RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJacksonJsonRedisSerializer(objectMapper))
        );
        RedisCacheConfiguration noteListConfiguration = baseConfiguration.serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(noteListSerializer)
        );
        RedisCacheConfiguration noteConfiguration = baseConfiguration.serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(noteSerializer)
        );

        return RedisCacheManager.builder(
                        RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory))
                .cacheDefaults(defaultConfiguration)
                .withInitialCacheConfigurations(Map.of(
                        "notesByUser", noteListConfiguration,
                        "noteById", noteConfiguration
                ))
                .build();
    }
}
