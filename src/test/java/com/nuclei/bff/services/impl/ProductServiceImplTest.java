package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.ProductDto;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.services.IProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private IProductService productService;

    @Mock
    private ICacheService cacheService;

    private ProductServiceImpl productServiceImpl;

    @BeforeEach
    void setUp() {
        productServiceImpl = new ProductServiceImpl(productService, cacheService);
    }

    @Test
    void testCreate_ShouldCreateAndCache() {
        // Given
        final ProductDto inputProduct = createTestProduct("product-123", "Test Product");
        final ProductDto createdProduct = createTestProduct("product-123", "Test Product");
        
        when(productService.create(inputProduct)).thenReturn(createdProduct);

        // When
        final ProductDto result = productServiceImpl.create(inputProduct);

        // Then
        assertNotNull(result);
        assertEquals(createdProduct, result);
        verify(productService).create(inputProduct);
        verify(cacheService).setProduct("product-123", createdProduct);
        verify(cacheService).invalidateProductLists();
    }

    @Test
    void testCreate_WithNullId_ShouldNotCache() {
        // Given
        final ProductDto inputProduct = createTestProduct(null, "Test Product");
        final ProductDto createdProduct = createTestProduct(null, "Test Product");
        
        when(productService.create(inputProduct)).thenReturn(createdProduct);

        // When
        final ProductDto result = productServiceImpl.create(inputProduct);

        // Then
        assertNotNull(result);
        verify(productService).create(inputProduct);
        verify(cacheService, never()).setProduct(anyString(), any(ProductDto.class));
        verify(cacheService, never()).invalidateProductLists();
    }

    @Test
    void testGet_WithCacheHit_ShouldReturnCachedProduct() {
        // Given
        final String productId = "product-123";
        final ProductDto cachedProduct = createTestProduct(productId, "Cached Product");
        
        when(cacheService.getProduct(productId)).thenReturn(cachedProduct);

        // When
        final ProductDto result = productServiceImpl.get(productId);

        // Then
        assertNotNull(result);
        assertEquals(cachedProduct, result);
        verify(cacheService).getProduct(productId);
        verifyNoInteractions(productService);
    }

    @Test
    void testGet_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final String productId = "product-123";
        final ProductDto serviceProduct = createTestProduct(productId, "Service Product");
        
        when(cacheService.getProduct(productId)).thenReturn(null);
        when(productService.get(productId)).thenReturn(serviceProduct);

        // When
        final ProductDto result = productServiceImpl.get(productId);

        // Then
        assertNotNull(result);
        assertEquals(serviceProduct, result);
        verify(cacheService).getProduct(productId);
        verify(productService).get(productId);
        verify(cacheService).setProduct(productId, serviceProduct);
    }

    @Test
    void testGet_WithNullResult_ShouldNotCache() {
        // Given
        final String productId = "product-123";
        
        when(cacheService.getProduct(productId)).thenReturn(null);
        when(productService.get(productId)).thenReturn(null);

        // When
        final ProductDto result = productServiceImpl.get(productId);

        // Then
        assertNull(result);
        verify(cacheService).getProduct(productId);
        verify(productService).get(productId);
        verify(cacheService, never()).setProduct(anyString(), any(ProductDto.class));
    }

    @Test
    void testUpdate_ShouldUpdateAndCache() {
        // Given
        final String productId = "product-123";
        final ProductDto inputProduct = createTestProduct(productId, "Updated Product");
        final ProductDto updatedProduct = createTestProduct(productId, "Updated Product");
        
        when(productService.update(productId, inputProduct)).thenReturn(updatedProduct);

        // When
        final ProductDto result = productServiceImpl.update(productId, inputProduct);

        // Then
        assertNotNull(result);
        assertEquals(updatedProduct, result);
        verify(productService).update(productId, inputProduct);
        verify(cacheService).setProduct(productId, updatedProduct);
        verify(cacheService).invalidateProductLists();
    }

    @Test
    void testDelete_WithSuccess_ShouldInvalidateCache() {
        // Given
        final String productId = "product-123";
        
        when(productService.delete(productId)).thenReturn(true);

        // When
        final boolean result = productServiceImpl.delete(productId);

        // Then
        assertTrue(result);
        verify(productService).delete(productId);
        verify(cacheService).invalidateProduct(productId);
    }

    @Test
    void testDelete_WithFailure_ShouldNotInvalidateCache() {
        // Given
        final String productId = "product-123";
        
        when(productService.delete(productId)).thenReturn(false);

        // When
        final boolean result = productServiceImpl.delete(productId);

        // Then
        assertFalse(result);
        verify(productService).delete(productId);
        verify(cacheService, never()).invalidateProduct(anyString());
    }

    @Test
    void testList_WithCacheHit_ShouldReturnCachedList() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final Boolean onlyAvailable = true;
        final List<ProductDto> cachedProducts = Arrays.asList(
            createTestProduct("product-1", "Product 1"),
            createTestProduct("product-2", "Product 2")
        );
        
        when(cacheService.getProductList(anyString())).thenReturn(cachedProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(page, size, onlyAvailable);

        // Then
        assertNotNull(result);
        assertEquals(cachedProducts, result);
        verify(cacheService).getProductList(anyString());
        verifyNoInteractions(productService);
    }

    @Test
    void testList_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final Boolean onlyAvailable = true;
        final List<ProductDto> serviceProducts = Arrays.asList(
            createTestProduct("product-1", "Product 1"),
            createTestProduct("product-2", "Product 2")
        );
        
        when(cacheService.getProductList(anyString())).thenReturn(null);
        when(productService.list(page, size, onlyAvailable)).thenReturn(serviceProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(page, size, onlyAvailable);

        // Then
        assertNotNull(result);
        assertEquals(serviceProducts, result);
        verify(cacheService).getProductList(anyString());
        verify(productService).list(page, size, onlyAvailable);
        verify(cacheService).setProductList(anyString(), eq(serviceProducts));
    }

    @Test
    void testList_WithEmptyResult_ShouldNotCache() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final Boolean onlyAvailable = true;
        final List<ProductDto> emptyProducts = Collections.emptyList();
        
        when(cacheService.getProductList(anyString())).thenReturn(null);
        when(productService.list(page, size, onlyAvailable)).thenReturn(emptyProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(page, size, onlyAvailable);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(cacheService).getProductList(anyString());
        verify(productService).list(page, size, onlyAvailable);
        verify(cacheService, never()).setProductList(anyString(), anyList());
    }

    @Test
    void testList_WithNullParameters_ShouldUseDefaults() {
        // Given
        final List<ProductDto> serviceProducts = Arrays.asList(createTestProduct("product-1", "Product 1"));
        
        lenient().when(cacheService.getProductList(anyString())).thenReturn(null);
        lenient().when(productService.list(null, null, null)).thenReturn(serviceProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(null, null, null);

        // Then
        assertNotNull(result);
        verify(productService).list(null, null, null);
    }

    @Test
    void testListWithFilters_WithCacheHit_ShouldReturnCachedList() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final Boolean onlyAvailable = true;
        final Double minPrice = 10.0;
        final Double maxPrice = 100.0;
        final String currency = "USD";
        final List<ProductDto> cachedProducts = Arrays.asList(createTestProduct("product-1", "Product 1"));
        
        when(cacheService.getProductList(anyString())).thenReturn(cachedProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(page, size, onlyAvailable, minPrice, maxPrice, currency);

        // Then
        assertNotNull(result);
        assertEquals(cachedProducts, result);
        verify(cacheService).getProductList(anyString());
        verifyNoInteractions(productService);
    }

    @Test
    void testListWithFilters_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final Integer page = 1;
        final Integer size = 10;
        final Boolean onlyAvailable = true;
        final Double minPrice = 10.0;
        final Double maxPrice = 100.0;
        final String currency = "USD";
        final List<ProductDto> serviceProducts = Arrays.asList(createTestProduct("product-1", "Product 1"));
        
        when(cacheService.getProductList(anyString())).thenReturn(null);
        when(productService.list(page, size, onlyAvailable, minPrice, maxPrice, currency)).thenReturn(serviceProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(page, size, onlyAvailable, minPrice, maxPrice, currency);

        // Then
        assertNotNull(result);
        assertEquals(serviceProducts, result);
        verify(cacheService).getProductList(anyString());
        verify(productService).list(page, size, onlyAvailable, minPrice, maxPrice, currency);
        verify(cacheService).setProductList(anyString(), eq(serviceProducts));
    }

    @Test
    void testListWithFilters_WithNullParameters_ShouldUseDefaults() {
        // Given
        final List<ProductDto> serviceProducts = Arrays.asList(createTestProduct("product-1", "Product 1"));
        
        lenient().when(cacheService.getProductList(anyString())).thenReturn(null);
        lenient().when(productService.list(null, null, null, null, null, null)).thenReturn(serviceProducts);

        // When
        final List<ProductDto> result = productServiceImpl.list(null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(productService).list(null, null, null, null, null, null);
    }

    // Helper methods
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
