package com.nuclei.bff.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisCacheUtil {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_PREFIX = "bff:";

    /**
     * Set cache with TTL
     */
    public void set(final String key, final Object value, final long ttlSeconds) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            redisTemplate.opsForValue().set(fullKey, value, ttlSeconds, TimeUnit.SECONDS);
            log.debug("Cache set: {} with TTL: {} seconds", fullKey, ttlSeconds);
        } catch (final Exception e) {
            log.error("Error setting cache for key: {}", key, e);
        }
    }

    /**
     * Set cache without expiration
     */
    public void set(final String key, final Object value) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            redisTemplate.opsForValue().set(fullKey, value);
            log.debug("Cache set: {} (no expiration)", fullKey);
        } catch (final Exception e) {
            log.error("Error setting cache for key: {}", key, e);
        }
    }

    /**
     * Get cache value
     */
    @SuppressWarnings("unchecked")
    public <T> T get(final String key, final Class<T> clazz) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            final Object value = redisTemplate.opsForValue().get(fullKey);
            if (value != null) {
                log.debug("Cache hit: {}", fullKey);
                return (T) value;
            }
            log.debug("Cache miss: {}", fullKey);
            return null;
        } catch (final Exception e) {
            log.error("Error getting cache for key: {}", key, e);
            return null;
        }
    }

    /**
     * Delete cache key
     */
    public void delete(final String key) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            redisTemplate.delete(fullKey);
            log.debug("Cache deleted: {}", fullKey);
        } catch (final Exception e) {
            log.error("Error deleting cache for key: {}", key, e);
        }
    }

    /**
     * Delete multiple cache keys
     */
    public void deletePattern(final String pattern) {
        try {
            final String fullPattern = CACHE_PREFIX + pattern;
            final Set<String> keys = redisTemplate.keys(fullPattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Cache pattern deleted: {} ({} keys)", fullPattern, keys.size());
            }
        } catch (final Exception e) {
            log.error("Error deleting cache pattern: {}", pattern, e);
        }
    }

    /**
     * Check if key exists
     */
    public boolean exists(final String key) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            final Boolean exists = redisTemplate.hasKey(fullKey);
            return Boolean.TRUE.equals(exists);
        } catch (final Exception e) {
            log.error("Error checking cache existence for key: {}", key, e);
            return false;
        }
    }

    /**
     * Get TTL for a key
     */
    public long getTtl(final String key) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            final Long ttl = redisTemplate.getExpire(fullKey, TimeUnit.SECONDS);
            return ttl != null ? ttl : -1;
        } catch (final Exception e) {
            log.error("Error getting TTL for key: {}", key, e);
            return -1;
        }
    }

    /**
     * Set TTL for existing key
     */
    public boolean setTtl(final String key, final long ttlSeconds) {
        try {
            final String fullKey = CACHE_PREFIX + key;
            final Boolean result = redisTemplate.expire(fullKey, ttlSeconds, TimeUnit.SECONDS);
            log.debug("TTL set for key: {} to {} seconds", fullKey, ttlSeconds);
            return Boolean.TRUE.equals(result);
        } catch (final Exception e) {
            log.error("Error setting TTL for key: {}", key, e);
            return false;
        }
    }

    /**
     * Clear all BFF cache
     */
    public void clearAll() {
        try {
            final String pattern = CACHE_PREFIX + "*";
            final Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("All BFF cache cleared: {} keys", keys.size());
            }
        } catch (final Exception e) {
            log.error("Error clearing all cache", e);
        }
    }
}
