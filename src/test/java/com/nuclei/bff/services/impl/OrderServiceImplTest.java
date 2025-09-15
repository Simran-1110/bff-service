package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.*;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.services.IOrderService;
import com.nuclei.bff.services.IProductService;
import com.nuclei.bff.services.IUserService;
import io.github.resilience4j.retry.annotation.Retry;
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
class OrderServiceImplTest {

    @Mock
    private IOrderService orderService;

    @Mock
    private IUserService userService;

    @Mock
    private IProductService productService;

    @Mock
    private ICacheService cacheService;

    private OrderServiceImpl orderServiceImpl;

    @BeforeEach
    void setUp() {
        orderServiceImpl = new OrderServiceImpl(orderService, userService, productService, cacheService);
    }

    @Test
    void testCreate_WithEnrichment_ShouldEnrichAndCache() {
        // Given
        final OrderDto inputOrder = createTestOrder("order-123", "user-123");
        final String idempotencyKey = "test-key";
        final boolean enrich = true;
        final OrderDto createdOrder = createTestOrder("order-123", "user-123");
        
        when(orderService.create(inputOrder, idempotencyKey)).thenReturn(createdOrder);
        when(userService.getById("user-123")).thenReturn(createTestUser("user-123"));
        when(productService.get("product-123")).thenReturn(createTestProduct("product-123"));

        // When
        final OrderDto result = orderServiceImpl.create(inputOrder, idempotencyKey, enrich);

        // Then
        assertNotNull(result);
        verify(orderService).create(inputOrder, idempotencyKey);
        verify(cacheService).setOrder("order-123", createdOrder);
        verify(cacheService).invalidateOrderLists();
        verify(userService).getById("user-123");
        verify(productService).get("product-123");
    }

    @Test
    void testCreate_WithoutEnrichment_ShouldNotEnrich() {
        // Given
        final OrderDto inputOrder = createTestOrder("order-123", "user-123");
        final String idempotencyKey = "test-key";
        final boolean enrich = false;
        final OrderDto createdOrder = createTestOrder("order-123", "user-123");
        
        when(orderService.create(inputOrder, idempotencyKey)).thenReturn(createdOrder);

        // When
        final OrderDto result = orderServiceImpl.create(inputOrder, idempotencyKey, enrich);

        // Then
        assertNotNull(result);
        verify(orderService).create(inputOrder, idempotencyKey);
        verify(cacheService).setOrder("order-123", createdOrder);
        verify(cacheService).invalidateOrderLists();
        verifyNoInteractions(userService);
        verifyNoInteractions(productService);
    }

    @Test
    void testGet_WithCacheHit_ShouldReturnCachedOrder() {
        // Given
        final String orderId = "order-123";
        final boolean enrich = false;
        final OrderDto cachedOrder = createTestOrder(orderId, "user-123");
        
        when(cacheService.getOrder(orderId)).thenReturn(cachedOrder);

        // When
        final OrderDto result = orderServiceImpl.get(orderId, enrich);

        // Then
        assertNotNull(result);
        assertEquals(cachedOrder, result);
        verify(cacheService).getOrder(orderId);
        verifyNoInteractions(orderService);
    }

    @Test
    void testGet_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final String orderId = "order-123";
        final boolean enrich = false;
        final OrderDto serviceOrder = createTestOrder(orderId, "user-123");
        
        when(cacheService.getOrder(orderId)).thenReturn(null);
        when(orderService.get(orderId, enrich)).thenReturn(serviceOrder);

        // When
        final OrderDto result = orderServiceImpl.get(orderId, enrich);

        // Then
        assertNotNull(result);
        assertEquals(serviceOrder, result);
        verify(cacheService).getOrder(orderId);
        verify(orderService).get(orderId, enrich);
        verify(cacheService).setOrder(orderId, serviceOrder);
    }

    @Test
    void testGet_WithEnrichment_ShouldEnrichOrder() {
        // Given
        final String orderId = "order-123";
        final boolean enrich = true;
        final OrderDto serviceOrder = createTestOrder(orderId, "user-123");
        
        when(orderService.get(orderId, enrich)).thenReturn(serviceOrder);
        when(userService.getById("user-123")).thenReturn(createTestUser("user-123"));
        when(productService.get("product-123")).thenReturn(createTestProduct("product-123"));

        // When
        final OrderDto result = orderServiceImpl.get(orderId, enrich);

        // Then
        assertNotNull(result);
        verify(orderService).get(orderId, enrich);
        verify(cacheService).setOrder(orderId, serviceOrder);
        verify(userService).getById("user-123");
        verify(productService).get("product-123");
    }

    @Test
    void testList_WithCacheHit_ShouldReturnCachedList() {
        // Given
        final Pagination pagination = new Pagination(1, 10);
        final String userId = "user-123";
        final String status = "PENDING";
        final String createdFrom = "2023-01-01";
        final String createdTo = "2023-12-31";
        final boolean enrich = false;
        final List<OrderDto> cachedOrders = Arrays.asList(createTestOrder("order-1", userId));
        
        when(cacheService.getOrderList(anyString())).thenReturn(cachedOrders);

        // When
        final List<OrderDto> result = orderServiceImpl.list(pagination, userId, status, createdFrom, createdTo, enrich);

        // Then
        assertNotNull(result);
        assertEquals(cachedOrders, result);
        verify(cacheService).getOrderList(anyString());
        verifyNoInteractions(orderService);
    }

    @Test
    void testList_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final Pagination pagination = new Pagination(1, 10);
        final String userId = "user-123";
        final String status = "PENDING";
        final String createdFrom = "2023-01-01";
        final String createdTo = "2023-12-31";
        final boolean enrich = false;
        final List<OrderDto> serviceOrders = Arrays.asList(createTestOrder("order-1", userId));
        
        when(cacheService.getOrderList(anyString())).thenReturn(null);
        when(orderService.list(pagination, userId, status, createdFrom, createdTo, enrich)).thenReturn(serviceOrders);

        // When
        final List<OrderDto> result = orderServiceImpl.list(pagination, userId, status, createdFrom, createdTo, enrich);

        // Then
        assertNotNull(result);
        assertEquals(serviceOrders, result);
        verify(cacheService).getOrderList(anyString());
        verify(orderService).list(pagination, userId, status, createdFrom, createdTo, enrich);
        verify(cacheService).setOrderList(anyString(), eq(serviceOrders));
    }

    @Test
    void testList_WithEnrichment_ShouldEnrichOrders() {
        // Given
        final Pagination pagination = new Pagination(1, 10);
        final String userId = "user-123";
        final String status = "PENDING";
        final String createdFrom = "2023-01-01";
        final String createdTo = "2023-12-31";
        final boolean enrich = true;
        final List<OrderDto> serviceOrders = Arrays.asList(createTestOrder("order-1", userId));
        
        when(orderService.list(pagination, userId, status, createdFrom, createdTo, enrich)).thenReturn(serviceOrders);
        when(userService.getById("user-123")).thenReturn(createTestUser("user-123"));
        when(productService.get("product-123")).thenReturn(createTestProduct("product-123"));

        // When
        final List<OrderDto> result = orderServiceImpl.list(pagination, userId, status, createdFrom, createdTo, enrich);

        // Then
        assertNotNull(result);
        verify(orderService).list(pagination, userId, status, createdFrom, createdTo, enrich);
        verify(cacheService).setOrderList(anyString(), anyList());
        verify(userService).getById("user-123");
        verify(productService).get("product-123");
    }

    @Test
    void testUpdateStatus_ShouldUpdateAndCache() {
        // Given
        final String orderId = "order-123";
        final UpdateOrderStatusRequestDto request = new UpdateOrderStatusRequestDto();
        final boolean enrich = false;
        final OrderDto updatedOrder = createTestOrder(orderId, "user-123");
        
        when(orderService.updateStatus(orderId, request)).thenReturn(updatedOrder);

        // When
        final OrderDto result = orderServiceImpl.updateStatus(orderId, request, enrich);

        // Then
        assertNotNull(result);
        assertEquals(updatedOrder, result);
        verify(orderService).updateStatus(orderId, request);
        verify(cacheService).setOrder(orderId, updatedOrder);
        verify(cacheService).invalidateOrderLists();
    }

    @Test
    void testCancel_ShouldCancelAndCache() {
        // Given
        final String orderId = "order-123";
        final String reason = "Customer request";
        final boolean issueRefund = true;
        final Long expectedVersion = 1L;
        final boolean enrich = false;
        final OrderDto cancelledOrder = createTestOrder(orderId, "user-123");
        
        when(orderService.cancel(orderId, reason, issueRefund, expectedVersion)).thenReturn(cancelledOrder);

        // When
        final OrderDto result = orderServiceImpl.cancel(orderId, reason, issueRefund, expectedVersion, enrich);

        // Then
        assertNotNull(result);
        assertEquals(cancelledOrder, result);
        verify(orderService).cancel(orderId, reason, issueRefund, expectedVersion);
        verify(cacheService).setOrder(orderId, cancelledOrder);
        verify(cacheService).invalidateOrderLists();
    }

    // Note: enrich method is private, so we test it indirectly through public methods

    // Helper methods
    private OrderDto createTestOrder(final String orderId, final String userId) {
        final OrderDto order = new OrderDto();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus("PENDING");
        
        final OrderDto.Item item = new OrderDto.Item();
        item.setProductId("product-123");
        item.setQuantity(1);
        order.setItems(Arrays.asList(item));
        
        return order;
    }

    private UserDto createTestUser(final String userId) {
        final UserDto user = new UserDto();
        user.setUserId(userId);
        user.setEmail("test@example.com");
        user.setFullName("Test User");
        user.setRole("USER");
        return user;
    }

    private ProductDto createTestProduct(final String productId) {
        final ProductDto product = new ProductDto();
        product.setId(productId);
        product.setName("Test Product");
        product.setDescription("Test Description");
        return product;
    }
}
