package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.services.ICouponService;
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
class CouponServiceImplTest {

    @Mock
    private ICouponService couponService;

    @Mock
    private ICacheService cacheService;

    private CouponServiceImpl couponServiceImpl;

    @BeforeEach
    void setUp() {
        couponServiceImpl = new CouponServiceImpl(couponService, cacheService);
    }

    @Test
    void testCreate_WithValidCoupon_ShouldCreateAndCache() {
        // Given
        final String code = "SAVE20";
        final Double discountPercentage = 20.0;
        final CouponDto createdCoupon = createTestCoupon("coupon-123", code, discountPercentage);
        
        when(couponService.create(code, discountPercentage)).thenReturn(createdCoupon);

        // When
        final CouponDto result = couponServiceImpl.create(code, discountPercentage);

        // Then
        assertNotNull(result);
        assertEquals(createdCoupon, result);
        verify(couponService).create(code, discountPercentage);
        verify(cacheService).setCoupon(code, createdCoupon);
        verify(cacheService).invalidateCouponLists();
    }

    @Test
    void testCreate_WithNullCode_ShouldNotCache() {
        // Given
        final String code = null;
        final Double discountPercentage = 20.0;
        final CouponDto createdCoupon = createTestCoupon("coupon-123", null, discountPercentage);
        
        when(couponService.create(code, discountPercentage)).thenReturn(createdCoupon);

        // When
        final CouponDto result = couponServiceImpl.create(code, discountPercentage);

        // Then
        assertNotNull(result);
        verify(couponService).create(code, discountPercentage);
        verify(cacheService, never()).setCoupon(anyString(), any(CouponDto.class));
        verify(cacheService, never()).invalidateCouponLists();
    }

    @Test
    void testGetByCode_WithCacheHit_ShouldReturnCachedCoupon() {
        // Given
        final String code = "SAVE20";
        final CouponDto cachedCoupon = createTestCoupon("coupon-123", code, 20.0);
        
        when(cacheService.getCoupon(code)).thenReturn(cachedCoupon);

        // When
        final CouponDto result = couponServiceImpl.getByCode(code);

        // Then
        assertNotNull(result);
        assertEquals(cachedCoupon, result);
        verify(cacheService).getCoupon(code);
        verifyNoInteractions(couponService);
    }

    @Test
    void testGetByCode_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final String code = "SAVE20";
        final CouponDto serviceCoupon = createTestCoupon("coupon-123", code, 20.0);
        
        when(cacheService.getCoupon(code)).thenReturn(null);
        when(couponService.getByCode(code)).thenReturn(serviceCoupon);

        // When
        final CouponDto result = couponServiceImpl.getByCode(code);

        // Then
        assertNotNull(result);
        assertEquals(serviceCoupon, result);
        verify(cacheService).getCoupon(code);
        verify(couponService).getByCode(code);
        verify(cacheService).setCoupon(code, serviceCoupon);
    }

    @Test
    void testGetByCode_WithNullResult_ShouldNotCache() {
        // Given
        final String code = "INVALID";
        
        when(cacheService.getCoupon(code)).thenReturn(null);
        when(couponService.getByCode(code)).thenReturn(null);

        // When
        final CouponDto result = couponServiceImpl.getByCode(code);

        // Then
        assertNull(result);
        verify(cacheService).getCoupon(code);
        verify(couponService).getByCode(code);
        verify(cacheService, never()).setCoupon(anyString(), any(CouponDto.class));
    }

    @Test
    void testUpdate_ShouldUpdateAndCache() {
        // Given
        final String code = "SAVE20";
        final Double discountPercentage = 25.0;
        final Boolean isActive = true;
        final CouponDto updatedCoupon = createTestCoupon("coupon-123", code, discountPercentage);
        
        when(couponService.update(code, discountPercentage, isActive)).thenReturn(updatedCoupon);

        // When
        final CouponDto result = couponServiceImpl.update(code, discountPercentage, isActive);

        // Then
        assertNotNull(result);
        assertEquals(updatedCoupon, result);
        verify(couponService).update(code, discountPercentage, isActive);
        verify(cacheService).setCoupon(code, updatedCoupon);
        verify(cacheService).invalidateCouponLists();
    }

    @Test
    void testDelete_WithSuccess_ShouldInvalidateCache() {
        // Given
        final String code = "SAVE20";
        
        when(couponService.delete(code)).thenReturn(true);

        // When
        final boolean result = couponServiceImpl.delete(code);

        // Then
        assertTrue(result);
        verify(couponService).delete(code);
        verify(cacheService).invalidateCoupon(code);
    }

    @Test
    void testDelete_WithFailure_ShouldNotInvalidateCache() {
        // Given
        final String code = "INVALID";
        
        when(couponService.delete(code)).thenReturn(false);

        // When
        final boolean result = couponServiceImpl.delete(code);

        // Then
        assertFalse(result);
        verify(couponService).delete(code);
        verify(cacheService, never()).invalidateCoupon(anyString());
    }

    @Test
    void testList_WithCacheHit_ShouldReturnCachedList() {
        // Given
        final Pagination pagination = new Pagination(1, 10);
        final Boolean isActive = true;
        final List<CouponDto> cachedCoupons = Arrays.asList(
            createTestCoupon("coupon-1", "SAVE10", 10.0),
            createTestCoupon("coupon-2", "SAVE20", 20.0)
        );
        
        when(cacheService.getCouponList(anyString())).thenReturn(cachedCoupons);

        // When
        final List<CouponDto> result = couponServiceImpl.list(pagination, isActive);

        // Then
        assertNotNull(result);
        assertEquals(cachedCoupons, result);
        verify(cacheService).getCouponList(anyString());
        verifyNoInteractions(couponService);
    }

    @Test
    void testList_WithCacheMiss_ShouldFetchFromService() {
        // Given
        final Pagination pagination = new Pagination(1, 10);
        final Boolean isActive = true;
        final List<CouponDto> serviceCoupons = Arrays.asList(
            createTestCoupon("coupon-1", "SAVE10", 10.0),
            createTestCoupon("coupon-2", "SAVE20", 20.0)
        );
        
        when(cacheService.getCouponList(anyString())).thenReturn(null);
        when(couponService.list(pagination, isActive)).thenReturn(serviceCoupons);

        // When
        final List<CouponDto> result = couponServiceImpl.list(pagination, isActive);

        // Then
        assertNotNull(result);
        assertEquals(serviceCoupons, result);
        verify(cacheService).getCouponList(anyString());
        verify(couponService).list(pagination, isActive);
        verify(cacheService).setCouponList(anyString(), eq(serviceCoupons));
    }

    @Test
    void testList_WithEmptyResult_ShouldNotCache() {
        // Given
        final Pagination pagination = new Pagination(1, 10);
        final Boolean isActive = true;
        final List<CouponDto> emptyCoupons = Collections.emptyList();
        
        when(cacheService.getCouponList(anyString())).thenReturn(null);
        when(couponService.list(pagination, isActive)).thenReturn(emptyCoupons);

        // When
        final List<CouponDto> result = couponServiceImpl.list(pagination, isActive);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(cacheService).getCouponList(anyString());
        verify(couponService).list(pagination, isActive);
        verify(cacheService, never()).setCouponList(anyString(), anyList());
    }

    // Helper methods
    private CouponDto createTestCoupon(final String id, final String code, final Double discountPercentage) {
        final CouponDto coupon = new CouponDto();
        coupon.setId(id);
        coupon.setCode(code);
        coupon.setDiscountPercentage(discountPercentage);
        coupon.setIsActive(true);
        return coupon;
    }
}
