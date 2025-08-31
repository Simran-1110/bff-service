package com.nuclei.bff.services;

import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.ports.ICouponService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouponServiceFacade {

    private final ICouponService couponService;
    private final ICacheService cacheService;

    @Retry(name = "grpc-default")
    public CouponView create(String code, Double discountPercentage) {
        CouponView created = couponService.create(code, discountPercentage);
        
        // Cache the newly created coupon
        if (created != null && created.getCode() != null) {
            cacheService.setCoupon(created.getCode(), created);
            // Invalidate coupon lists as they might have changed
            cacheService.invalidateCouponLists();
        }
        
        return created;
    }

    @Retry(name = "grpc-default")
    public CouponView getByCode(String code) {
        // Try to get from cache first
        CouponView cached = cacheService.getCoupon(code);
        if (cached != null) {
            log.debug("Coupon cache hit for code: {}", code);
            return cached;
        }
        
        // If not in cache, get from service
        log.debug("Coupon cache miss for code: {}", code);
        CouponView coupon = couponService.getByCode(code);
        
        // Cache the result if found
        if (coupon != null) {
            cacheService.setCoupon(code, coupon);
        }
        
        return coupon;
    }

    @Retry(name = "grpc-default")
    public CouponView update(String code, Double discountPercentage, Boolean isActive) {
        CouponView updated = couponService.update(code, discountPercentage, isActive);
        
        // Update cache with new data
        if (updated != null) {
            cacheService.setCoupon(code, updated);
            // Invalidate coupon lists as they might have changed
            cacheService.invalidateCouponLists();
        }
        
        return updated;
    }

    @Retry(name = "grpc-default")
    public boolean delete(String code) {
        boolean deleted = couponService.delete(code);
        
        // Remove from cache if deletion was successful
        if (deleted) {
            cacheService.invalidateCoupon(code);
        }
        
        return deleted;
    }

    @Retry(name = "grpc-default")
    public List<CouponView> list(Pagination p, Boolean isActive) {
        // Create cache key based on parameters
        String cacheKey = String.format("page_%d_size_%d_active_%s", 
            p.getPage(), p.getPageSize(), 
            isActive != null ? isActive : "all");
        
        // Try to get from cache first
        List<CouponView> cached = cacheService.getCouponList(cacheKey);
        if (cached != null) {
            log.debug("Coupon list cache hit for key: {}", cacheKey);
            return cached;
        }
        
        // If not in cache, get from service
        log.debug("Coupon list cache miss for key: {}", cacheKey);
        List<CouponView> coupons = couponService.list(p, isActive);
        
        // Cache the result if found
        if (coupons != null && !coupons.isEmpty()) {
            cacheService.setCouponList(cacheKey, coupons);
        }
        
        return coupons;
    }
}
