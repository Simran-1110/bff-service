package com.nuclei.bff.util;

import com.nuclei.bff.dto.ProductDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisCacheUtilTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private RedisCacheUtil redisCacheUtil;

    @BeforeEach
    void setUp() {
        redisCacheUtil = new RedisCacheUtil(redisTemplate);
        // Only stub when needed by individual tests
    }

    @Test
    void testSet_WithTtl_ShouldSetWithExpiration() {
        // Given
        final String key = "test-key";
        final Object value = "test-value";
        final long ttlSeconds = 3600L;
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisCacheUtil.set(key, value, ttlSeconds);

        // Then
        verify(valueOperations).set("bff:" + key, value, ttlSeconds, TimeUnit.SECONDS);
    }

    @Test
    void testSet_WithoutTtl_ShouldSetWithoutExpiration() {
        // Given
        final String key = "test-key";
        final Object value = "test-value";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisCacheUtil.set(key, value);

        // Then
        verify(valueOperations).set("bff:" + key, value);
    }

    @Test
    void testGet_WithExistingValue_ShouldReturnValue() {
        // Given
        final String key = "test-key";
        final String expectedValue = "test-value";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("bff:" + key)).thenReturn(expectedValue);

        // When
        final String result = redisCacheUtil.get(key, String.class);

        // Then
        assertNotNull(result);
        assertEquals(expectedValue, result);
        verify(valueOperations).get("bff:" + key);
    }

    @Test
    void testGet_WithNonExistingValue_ShouldReturnNull() {
        // Given
        final String key = "test-key";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("bff:" + key)).thenReturn(null);

        // When
        final String result = redisCacheUtil.get(key, String.class);

        // Then
        assertNull(result);
        verify(valueOperations).get("bff:" + key);
    }

    @Test
    void testGet_WithException_ShouldReturnNull() {
        // Given
        final String key = "test-key";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("bff:" + key)).thenThrow(new RuntimeException("Redis error"));

        // When
        final String result = redisCacheUtil.get(key, String.class);

        // Then
        assertNull(result);
        verify(valueOperations).get("bff:" + key);
    }

    @Test
    void testDelete_ShouldDeleteKey() {
        // Given
        final String key = "test-key";

        // When
        redisCacheUtil.delete(key);

        // Then
        verify(redisTemplate).delete("bff:" + key);
    }

    @Test
    void testDeletePattern_WithMatchingKeys_ShouldDeleteKeys() {
        // Given
        final String pattern = "test-*";
        final Set<String> keys = Set.of("bff:test-1", "bff:test-2");
        when(redisTemplate.keys("bff:" + pattern)).thenReturn(keys);

        // When
        redisCacheUtil.deletePattern(pattern);

        // Then
        verify(redisTemplate).keys("bff:" + pattern);
        verify(redisTemplate).delete(keys);
    }

    @Test
    void testDeletePattern_WithNoMatchingKeys_ShouldNotDelete() {
        // Given
        final String pattern = "test-*";
        when(redisTemplate.keys("bff:" + pattern)).thenReturn(Collections.emptySet());

        // When
        redisCacheUtil.deletePattern(pattern);

        // Then
        verify(redisTemplate).keys("bff:" + pattern);
        verify(redisTemplate, never()).delete(anySet());
    }

    @Test
    void testExists_WithExistingKey_ShouldReturnTrue() {
        // Given
        final String key = "test-key";
        when(redisTemplate.hasKey("bff:" + key)).thenReturn(true);

        // When
        final boolean result = redisCacheUtil.exists(key);

        // Then
        assertTrue(result);
        verify(redisTemplate).hasKey("bff:" + key);
    }

    @Test
    void testExists_WithNonExistingKey_ShouldReturnFalse() {
        // Given
        final String key = "test-key";
        when(redisTemplate.hasKey("bff:" + key)).thenReturn(false);

        // When
        final boolean result = redisCacheUtil.exists(key);

        // Then
        assertFalse(result);
        verify(redisTemplate).hasKey("bff:" + key);
    }

    @Test
    void testGetTtl_WithExistingKey_ShouldReturnTtl() {
        // Given
        final String key = "test-key";
        final long expectedTtl = 3600L;
        when(redisTemplate.getExpire("bff:" + key, TimeUnit.SECONDS)).thenReturn(expectedTtl);

        // When
        final long result = redisCacheUtil.getTtl(key);

        // Then
        assertEquals(expectedTtl, result);
        verify(redisTemplate).getExpire("bff:" + key, TimeUnit.SECONDS);
    }

    @Test
    void testGetTtl_WithNonExistingKey_ShouldReturnMinusOne() {
        // Given
        final String key = "test-key";
        when(redisTemplate.getExpire("bff:" + key, TimeUnit.SECONDS)).thenReturn(null);

        // When
        final long result = redisCacheUtil.getTtl(key);

        // Then
        assertEquals(-1L, result);
        verify(redisTemplate).getExpire("bff:" + key, TimeUnit.SECONDS);
    }

    @Test
    void testSetTtl_WithExistingKey_ShouldSetTtl() {
        // Given
        final String key = "test-key";
        final long ttlSeconds = 3600L;
        when(redisTemplate.expire("bff:" + key, ttlSeconds, TimeUnit.SECONDS)).thenReturn(true);

        // When
        final boolean result = redisCacheUtil.setTtl(key, ttlSeconds);

        // Then
        assertTrue(result);
        verify(redisTemplate).expire("bff:" + key, ttlSeconds, TimeUnit.SECONDS);
    }

    @Test
    void testSetTtl_WithNonExistingKey_ShouldReturnFalse() {
        // Given
        final String key = "test-key";
        final long ttlSeconds = 3600L;
        when(redisTemplate.expire("bff:" + key, ttlSeconds, TimeUnit.SECONDS)).thenReturn(false);

        // When
        final boolean result = redisCacheUtil.setTtl(key, ttlSeconds);

        // Then
        assertFalse(result);
        verify(redisTemplate).expire("bff:" + key, ttlSeconds, TimeUnit.SECONDS);
    }

    @Test
    void testClearAll_WithExistingKeys_ShouldClearAll() {
        // Given
        final Set<String> keys = Set.of("bff:key1", "bff:key2");
        when(redisTemplate.keys("bff:*")).thenReturn(keys);

        // When
        redisCacheUtil.clearAll();

        // Then
        verify(redisTemplate).keys("bff:*");
        verify(redisTemplate).delete(keys);
    }

    @Test
    void testClearAll_WithNoKeys_ShouldNotDelete() {
        // Given
        when(redisTemplate.keys("bff:*")).thenReturn(Collections.emptySet());

        // When
        redisCacheUtil.clearAll();

        // Then
        verify(redisTemplate).keys("bff:*");
        verify(redisTemplate, never()).delete(anySet());
    }

    @Test
    void testGet_WithComplexObject_ShouldReturnObject() {
        // Given
        final String key = "test-key";
        final ProductDto expectedProduct = createTestProduct("product-123", "Test Product");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("bff:" + key)).thenReturn(expectedProduct);

        // When
        final ProductDto result = redisCacheUtil.get(key, ProductDto.class);

        // Then
        assertNotNull(result);
        assertEquals(expectedProduct.getId(), result.getId());
        assertEquals(expectedProduct.getName(), result.getName());
        verify(valueOperations).get("bff:" + key);
    }

    @Test
    void testGet_WithList_ShouldReturnList() {
        // Given
        final String key = "test-key";
        final List<String> expectedList = Arrays.asList("item1", "item2", "item3");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("bff:" + key)).thenReturn(expectedList);

        // When
        final List<String> result = redisCacheUtil.get(key, List.class);

        // Then
        assertNotNull(result);
        assertEquals(expectedList, result);
        verify(valueOperations).get("bff:" + key);
    }

    // Helper method to create test product
    private ProductDto createTestProduct(final String id, final String name) {
        final ProductDto product = new ProductDto();
        product.setId(id);
        product.setName(name);
        product.setDescription("Test Description");
        product.setPrice(99.99);
        product.setCurrency("USD");
        product.setStatus("ACTIVE");
        return product;
    }
}