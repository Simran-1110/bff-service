package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.OrderDto;
import com.nuclei.bff.dto.ProductDto;
import com.nuclei.bff.dto.UserDto;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.util.RedisCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class RedisCacheServiceImpl implements ICacheService {

  private static final String UNCHECKED_SUPPRESSION = "unchecked";

    private final RedisCacheUtil cacheUtil;

    public RedisCacheServiceImpl(final RedisCacheUtil cacheUtil) {
        this.cacheUtil = cacheUtil;
    }

    // TTL values from configuration
    @Value("${cache.ttl.product.details:3600}")
    private long productDetailsTtl;

    @Value("${cache.ttl.product.list:1800}")
    private long productListTtl;

    @Value("${cache.ttl.user.profile:1800}")
    private long userProfileTtl;

    @Value("${cache.ttl.user.list:900}")
    private long userListTtl;

    @Value("${cache.ttl.order.details:900}")
    private long orderDetailsTtl;

    @Value("${cache.ttl.order.list:600}")
    private long orderListTtl;

    @Value("${cache.ttl.coupon.details:3600}")
    private long couponDetailsTtl;

    @Value("${cache.ttl.coupon.list:1800}")
    private long couponListTtl;

    // Product caching
    @Override
    public ProductDto getProduct(final String productId) {
        return cacheUtil.get("product:" + productId, ProductDto.class);
    }

    @Override
    public void setProduct(final String productId, final ProductDto product) {
        cacheUtil.set("product:" + productId, product, productDetailsTtl);
    }

    @Override
    @SuppressWarnings(UNCHECKED_SUPPRESSION)
    public List<ProductDto> getProductList(final String key) {
        return cacheUtil.get("product:list:" + key, List.class);
    }

    @Override
    public void setProductList(final String key, final List<ProductDto> products) {
        cacheUtil.set("product:list:" + key, products, productListTtl);
    }

    @Override
    public void invalidateProduct(final String productId) {
        cacheUtil.delete("product:" + productId);
        // Also invalidate lists that might contain this product
        cacheUtil.deletePattern("product:list:*");
        log.info("Invalidated product cache for productId: {}", productId);
    }

    @Override
    public void invalidateProductLists() {
        cacheUtil.deletePattern("product:list:*");
        log.info("Invalidated all product list caches");
    }

    // User caching
    @Override
    public UserDto getUser(final String userId) {
        return cacheUtil.get("user:" + userId, UserDto.class);
    }

    @Override
    public void setUser(final String userId, final UserDto user) {
        cacheUtil.set("user:" + userId, user, userProfileTtl);
    }

    @Override
    @SuppressWarnings(UNCHECKED_SUPPRESSION)
    public List<UserDto> getUserList(final String key) {
        return cacheUtil.get("user:list:" + key, List.class);
    }

    @Override
    public void setUserList(final String key, final List<UserDto> users) {
        cacheUtil.set("user:list:" + key, users, userListTtl);
    }

    @Override
    public void invalidateUser(final String userId) {
        cacheUtil.delete("user:" + userId);
        // Also invalidate lists that might contain this user
        cacheUtil.deletePattern("user:list:*");
        log.info("Invalidated user cache for userId: {}", userId);
    }

    @Override
    public void invalidateUserLists() {
        cacheUtil.deletePattern("user:list:*");
        log.info("Invalidated all user list caches");
    }

    // Order caching
    @Override
    public OrderDto getOrder(final String orderId) {
        return cacheUtil.get("order:" + orderId, OrderDto.class);
    }

    @Override
    public void setOrder(final String orderId, final OrderDto order) {
        cacheUtil.set("order:" + orderId, order, orderDetailsTtl);
    }

    @Override
    @SuppressWarnings(UNCHECKED_SUPPRESSION)
    public List<OrderDto> getOrderList(final String key) {
        return cacheUtil.get("order:list:" + key, List.class);
    }

    @Override
    public void setOrderList(final String key, final List<OrderDto> orders) {
        cacheUtil.set("order:list:" + key, orders, orderListTtl);
    }

    @Override
    public void invalidateOrder(final String orderId) {
        cacheUtil.delete("order:" + orderId);
        // Also invalidate lists that might contain this order
        cacheUtil.deletePattern("order:list:*");
        log.info("Invalidated order cache for orderId: {}", orderId);
    }

    @Override
    public void invalidateOrderLists() {
        cacheUtil.deletePattern("order:list:*");
        log.info("Invalidated all order list caches");
    }

    // Coupon caching
    @Override
    public CouponDto getCoupon(final String couponId) {
        return cacheUtil.get("coupon:" + couponId, CouponDto.class);
    }

    @Override
    public void setCoupon(final String couponId, final CouponDto coupon) {
        cacheUtil.set("coupon:" + couponId, coupon, couponDetailsTtl);
    }

    @Override
    @SuppressWarnings(UNCHECKED_SUPPRESSION)
    public List<CouponDto> getCouponList(final String key) {
        return cacheUtil.get("coupon:list:" + key, List.class);
    }

    @Override
    public void setCouponList(final String key, final List<CouponDto> coupons) {
        cacheUtil.set("coupon:list:" + key, coupons, couponListTtl);
    }

    @Override
    public void invalidateCoupon(final String couponId) {
        cacheUtil.delete("coupon:" + couponId);
        // Also invalidate lists that might contain this coupon
        cacheUtil.deletePattern("coupon:list:*");
        log.info("Invalidated coupon cache for couponId: {}", couponId);
    }

    @Override
    public void invalidateCouponLists() {
        cacheUtil.deletePattern("coupon:list:*");
        log.info("Invalidated all coupon list caches");
    }

    // General cache operations
    @Override
    public void clearAll() {
        cacheUtil.clearAll();
    }

    @Override
    public void clearByPattern(final String pattern) {
        cacheUtil.deletePattern(pattern);
    }
}
