package com.nuclei.bff.cache;

import com.nuclei.bff.dto.ProductView;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.services.RedisCacheServiceImpl;
import com.nuclei.bff.util.RedisCacheUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisCacheServiceTest {

    @Mock
    private RedisCacheUtil cacheUtil;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private ICacheService cacheService;

    @BeforeEach
    void setUp() {
        cacheService = new RedisCacheServiceImpl(cacheUtil);
        
        // Set TTL values for testing
        ReflectionTestUtils.setField(cacheService, "productDetailsTtl", 3600L);
        ReflectionTestUtils.setField(cacheService, "productListTtl", 1800L);
        ReflectionTestUtils.setField(cacheService, "userProfileTtl", 1800L);
        ReflectionTestUtils.setField(cacheService, "userListTtl", 900L);
        ReflectionTestUtils.setField(cacheService, "orderDetailsTtl", 900L);
        ReflectionTestUtils.setField(cacheService, "orderListTtl", 600L);
        ReflectionTestUtils.setField(cacheService, "couponDetailsTtl", 3600L);
        ReflectionTestUtils.setField(cacheService, "couponListTtl", 1800L);
    }

    @Test
    void testSetAndGetProduct() {
        // Given
        String productId = "test-product-123";
        ProductView product = new ProductView();
        product.setId(productId);
        product.setName("Test Product");

        // When
        cacheService.setProduct(productId, product);
        ProductView retrieved = cacheService.getProduct(productId);

        // Then
        verify(cacheUtil).set("product:" + productId, product, 3600L);
        verify(cacheUtil).get("product:" + productId, ProductView.class);
    }

    @Test
    void testSetAndGetProductList() {
        // Given
        String cacheKey = "test-list-key";
        List<ProductView> products = Arrays.asList(
            createProduct("1", "Product 1"),
            createProduct("2", "Product 2")
        );

        // When
        cacheService.setProductList(cacheKey, products);
        List<ProductView> retrieved = cacheService.getProductList(cacheKey);

        // Then
        verify(cacheUtil).set("product:list:" + cacheKey, products, 1800L);
        verify(cacheUtil).get("product:list:" + cacheKey, List.class);
    }

    @Test
    void testInvalidateProduct() {
        // Given
        String productId = "test-product-123";

        // When
        cacheService.invalidateProduct(productId);

        // Then
        verify(cacheUtil).delete("product:" + productId);
        verify(cacheUtil).deletePattern("product:list:*");
    }

    @Test
    void testInvalidateProductLists() {
        // When
        cacheService.invalidateProductLists();

        // Then
        verify(cacheUtil).deletePattern("product:list:*");
    }

    @Test
    void testClearAll() {
        // When
        cacheService.clearAll();

        // Then
        verify(cacheUtil).clearAll();
    }

    @Test
    void testClearByPattern() {
        // Given
        String pattern = "test-pattern";

        // When
        cacheService.clearByPattern(pattern);

        // Then
        verify(cacheUtil).deletePattern(pattern);
    }

    private ProductView createProduct(String id, String name) {
        ProductView product = new ProductView();
        product.setId(id);
        product.setName(name);
        return product;
    }
}
