package com.nuclei.bff.controllers;

import com.nuclei.bff.services.ICacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/cache")
@RequiredArgsConstructor
@Slf4j
public class CacheManagementController {

    private final ICacheService cacheService;

    @DeleteMapping("/clear-all")
    public ResponseEntity<Map<String, String>> clearAllCache() {
        log.info("Clearing all cache");
        cacheService.clearAll();
        Map<String, String> response = new HashMap<>();
        response.put("message", "All cache cleared successfully");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/products")
    public ResponseEntity<Map<String, String>> clearProductCache() {
        log.info("Clearing product cache");
        cacheService.invalidateProductLists();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product cache cleared successfully");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Map<String, String>> clearProductById(@PathVariable String productId) {
        log.info("Clearing cache for product: {}", productId);
        cacheService.invalidateProduct(productId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product cache cleared for ID: " + productId);
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users")
    public ResponseEntity<Map<String, String>> clearUserCache() {
        log.info("Clearing user cache");
        cacheService.invalidateUserLists();
        Map<String, String> response = new HashMap<>();
        response.put("message", "User cache cleared successfully");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Map<String, String>> clearUserById(@PathVariable String userId) {
        log.info("Clearing cache for user: {}", userId);
        cacheService.invalidateUser(userId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "User cache cleared for ID: " + userId);
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/orders")
    public ResponseEntity<Map<String, String>> clearOrderCache() {
        log.info("Clearing order cache");
        cacheService.invalidateOrderLists();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Order cache cleared successfully");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<Map<String, String>> clearOrderById(@PathVariable String orderId) {
        log.info("Clearing cache for order: {}", orderId);
        cacheService.invalidateOrder(orderId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Order cache cleared for ID: " + orderId);
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/coupons")
    public ResponseEntity<Map<String, String>> clearCouponCache() {
        log.info("Clearing coupon cache");
        cacheService.invalidateCouponLists();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Coupon cache cleared successfully");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/coupons/{couponId}")
    public ResponseEntity<Map<String, String>> clearCouponById(@PathVariable String couponId) {
        log.info("Clearing cache for coupon: {}", couponId);
        cacheService.invalidateCoupon(couponId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Coupon cache cleared for ID: " + couponId);
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/pattern/{pattern}")
    public ResponseEntity<Map<String, String>> clearByPattern(@PathVariable String pattern) {
        log.info("Clearing cache by pattern: {}", pattern);
        cacheService.clearByPattern(pattern);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Cache cleared for pattern: " + pattern);
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }
}
