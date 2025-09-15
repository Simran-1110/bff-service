package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.services.ICouponService;
import com.nuclei.bff.services.ICacheService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CouponServiceImpl {

    private static final String GRPC_DEFAULT_RETRY = "grpc-default";
    
    private final ICouponService couponService;
    private final ICacheService cacheService;

    public CouponServiceImpl(final ICouponService couponService, final ICacheService cacheService) {
        this.couponService = couponService;
        this.cacheService = cacheService;
    }

    @Retry(name = GRPC_DEFAULT_RETRY)
    public CouponDto create(final String code,
                            final Double discountPercentage) {
        final CouponDto created = couponService.create(code, discountPercentage);
        
        // Cache the newly created coupon
        if (created != null && created.getCode() != null) {
            cacheService.setCoupon(created.getCode(), created);
            // Invalidate coupon lists as they might have changed
            cacheService.invalidateCouponLists();
        }
        
        return created;
    }

    @Retry(name = GRPC_DEFAULT_RETRY)
    public CouponDto getByCode(final String code) {
        // Try to get from cache first
        final CouponDto cached = cacheService.getCoupon(code);
        if (cached != null) {
            log.debug("Coupon cache hit for code: {}", code);
            return cached;
        }
        
        // If not in cache, get from service
        log.debug("Coupon cache miss for code: {}", code);
        final CouponDto coupon = couponService.getByCode(code);
        
        // Cache the result if found
        if (coupon != null) {
            cacheService.setCoupon(code, coupon);
        }
        
        return coupon;
    }

    @Retry(name = GRPC_DEFAULT_RETRY)
    public CouponDto update(final String code,
                            final Double discountPercentage,
                            final Boolean isActive) {
        final CouponDto updated = couponService.update(code, discountPercentage, isActive);
        
        // Update cache with new data
        if (updated != null) {
            cacheService.setCoupon(code, updated);
            // Invalidate coupon lists as they might have changed
            cacheService.invalidateCouponLists();
        }
        
        return updated;
    }

    @Retry(name = GRPC_DEFAULT_RETRY)
    public boolean delete(final String code) {
        final boolean deleted = couponService.delete(code);
        
        // Remove from cache if deletion was successful
        if (deleted) {
            cacheService.invalidateCoupon(code);
        }
        
        return deleted;
    }

    @Retry(name = GRPC_DEFAULT_RETRY)
    public List<CouponDto> list(final Pagination p,
                                final Boolean isActive) {
        // Create cache key based on parameters
        final String cacheKey = String.format("page_%d_size_%d_active_%s", 
            p.getPage(), p.getPageSize(), 
            isActive != null ? isActive : "all");
        
        // Try to get from cache first
        final List<CouponDto> cached = cacheService.getCouponList(cacheKey);
        if (cached != null) {
            log.debug("Coupon list cache hit for key: {}", cacheKey);
            return cached;
        }
        
        // If not in cache, get from service
        log.debug("Coupon list cache miss for key: {}", cacheKey);
        final List<CouponDto> coupons = couponService.list(p, isActive);
        
        // Cache the result if found and not empty
        if (coupons != null && !coupons.isEmpty()) {
            cacheService.setCouponList(cacheKey, coupons);
        } else {
            log.debug("Not caching empty coupon list for key: {}", cacheKey);
        }
        
        return coupons;
    }
}
