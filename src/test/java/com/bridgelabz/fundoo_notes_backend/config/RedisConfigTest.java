package com.bridgelabz.fundoo_notes_backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Tests Redis configuration annotations and template serializer choices.
 * Ensures keys stay textual while Redis values use JSON serialization.
 */
class RedisConfigTest {
    private final RedisConfig config = new RedisConfig();
    // Confirms the class is registered as Spring configuration.
    @Test void classHasConfigurationAnnotation() { assertNotNull(RedisConfig.class.getAnnotation(Configuration.class)); }
    // Confirms the configured template uses a string key serializer.
    @Test void templateUsesStringKeySerializer() { var template = template(); assertAll(() -> assertInstanceOf(StringRedisSerializer.class, template.getKeySerializer()), () -> assertInstanceOf(StringRedisSerializer.class, template.getHashKeySerializer())); }
    // Confirms the configured template uses JSON value serializers.
    @Test void templateUsesJsonValueSerializers() { var template = template(); assertAll(() -> assertInstanceOf(GenericJacksonJsonRedisSerializer.class, template.getValueSerializer()), () -> assertInstanceOf(GenericJacksonJsonRedisSerializer.class, template.getHashValueSerializer())); }
    // Confirms template creation does not require a live Redis connection.
    @Test void templateCanBeCreatedWithConnectionFactory() { assertNotNull(template()); }
    // Confirms the Redis template factory method is exposed as a Spring bean.
    @Test void templateFactoryIsBeanMethod() throws NoSuchMethodException { assertNotNull(RedisConfig.class.getMethod("redisTemplate", RedisConnectionFactory.class, ObjectMapper.class).getAnnotation(org.springframework.context.annotation.Bean.class)); }
    // Confirms the configuration enables Spring's cache annotations.
    @Test void classEnablesCaching() { assertNotNull(RedisConfig.class.getAnnotation(EnableCaching.class)); }
    // Confirms the configuration creates a Redis cache manager bean.
    @Test void cacheManagerCanBeCreated() { assertNotNull(config.cacheManager(mock(RedisConnectionFactory.class), mock(ObjectMapper.class))); }
    // Creates a template with mocked connection and mapper dependencies.
    private RedisTemplate<String, Object> template() { return config.redisTemplate(mock(RedisConnectionFactory.class), mock(ObjectMapper.class)); }
}
