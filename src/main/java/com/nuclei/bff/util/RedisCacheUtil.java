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
    public void set(String key, Object value, long ttlSeconds) {
        try {
            String fullKey = CACHE_PREFIX + key;
            redisTemplate.opsForValue().set(fullKey, value, ttlSeconds, TimeUnit.SECONDS);
            log.debug("Cache set: {} with TTL: {} seconds", fullKey, ttlSeconds);
        } catch (Exception e) {
            log.error("Error setting cache for key: {}", key, e);
        }
    }

    /**
     * Set cache without expiration
     */
    public void set(String key, Object value) {
        try {
            String fullKey = CACHE_PREFIX + key;
            redisTemplate.opsForValue().set(fullKey, value);
            log.debug("Cache set: {} (no expiration)", fullKey);
        } catch (Exception e) {
            log.error("Error setting cache for key: {}", key, e);
        }
    }

    /**
     * Get cache value
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            String fullKey = CACHE_PREFIX + key;
            Object value = redisTemplate.opsForValue().get(fullKey);
            if (value != null) {
                log.debug("Cache hit: {}", fullKey);
                return (T) value;
            }
            log.debug("Cache miss: {}", fullKey);
            return null;
        } catch (Exception e) {
            log.error("Error getting cache for key: {}", key, e);
            return null;
        }
    }

    /**
     * Delete cache key
     */
    public void delete(String key) {
        try {
            String fullKey = CACHE_PREFIX + key;
            redisTemplate.delete(fullKey);
            log.debug("Cache deleted: {}", fullKey);
        } catch (Exception e) {
            log.error("Error deleting cache for key: {}", key, e);
        }
    }

    /**
     * Delete multiple cache keys
     */
    public void deletePattern(String pattern) {
        try {
            String fullPattern = CACHE_PREFIX + pattern;
            Set<String> keys = redisTemplate.keys(fullPattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Cache pattern deleted: {} ({} keys)", fullPattern, keys.size());
            }
        } catch (Exception e) {
            log.error("Error deleting cache pattern: {}", pattern, e);
        }
    }

    /**
     * Check if key exists
     */
    public boolean exists(String key) {
        try {
            String fullKey = CACHE_PREFIX + key;
            Boolean exists = redisTemplate.hasKey(fullKey);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Error checking cache existence for key: {}", key, e);
            return false;
        }
    }

    /**
     * Get TTL for a key
     */
    public long getTtl(String key) {
        try {
            String fullKey = CACHE_PREFIX + key;
            Long ttl = redisTemplate.getExpire(fullKey, TimeUnit.SECONDS);
            return ttl != null ? ttl : -1;
        } catch (Exception e) {
            log.error("Error getting TTL for key: {}", key, e);
            return -1;
        }
    }

    /**
     * Set TTL for existing key
     */
    public boolean setTtl(String key, long ttlSeconds) {
        try {
            String fullKey = CACHE_PREFIX + key;
            Boolean result = redisTemplate.expire(fullKey, ttlSeconds, TimeUnit.SECONDS);
            log.debug("TTL set for key: {} to {} seconds", fullKey, ttlSeconds);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Error setting TTL for key: {}", key, e);
            return false;
        }
    }

    /**
     * Clear all BFF cache
     */
    public void clearAll() {
        try {
            String pattern = CACHE_PREFIX + "*";
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("All BFF cache cleared: {} keys", keys.size());
            }
        } catch (Exception e) {
            log.error("Error clearing all cache", e);
        }
    }
}
