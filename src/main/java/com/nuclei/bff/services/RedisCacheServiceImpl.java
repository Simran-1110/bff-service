package com.nuclei.bff.services;

import com.nuclei.bff.dto.ProductView;
import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.util.RedisCacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisCacheServiceImpl implements ICacheService {

    private final RedisCacheUtil cacheUtil;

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
    public ProductView getProduct(String productId) {
        return cacheUtil.get("product:" + productId, ProductView.class);
    }

    @Override
    public void setProduct(String productId, ProductView product) {
        cacheUtil.set("product:" + productId, product, productDetailsTtl);
    }

    @Override
    public List<ProductView> getProductList(String key) {
        return cacheUtil.get("product:list:" + key, List.class);
    }

    @Override
    public void setProductList(String key, List<ProductView> products) {
        cacheUtil.set("product:list:" + key, products, productListTtl);
    }

    @Override
    public void invalidateProduct(String productId) {
        cacheUtil.delete("product:" + productId);
        // Also invalidate lists that might contain this product
        cacheUtil.deletePattern("product:list:*");
    }

    @Override
    public void invalidateProductLists() {
        cacheUtil.deletePattern("product:list:*");
    }

    // User caching
    @Override
    public UserView getUser(String userId) {
        return cacheUtil.get("user:" + userId, UserView.class);
    }

    @Override
    public void setUser(String userId, UserView user) {
        cacheUtil.set("user:" + userId, user, userProfileTtl);
    }

    @Override
    public List<UserView> getUserList(String key) {
        return cacheUtil.get("user:list:" + key, List.class);
    }

    @Override
    public void setUserList(String key, List<UserView> users) {
        cacheUtil.set("user:list:" + key, users, userListTtl);
    }

    @Override
    public void invalidateUser(String userId) {
        cacheUtil.delete("user:" + userId);
        // Also invalidate lists that might contain this user
        cacheUtil.deletePattern("user:list:*");
    }

    @Override
    public void invalidateUserLists() {
        cacheUtil.deletePattern("user:list:*");
    }

    // Order caching
    @Override
    public OrderView getOrder(String orderId) {
        return cacheUtil.get("order:" + orderId, OrderView.class);
    }

    @Override
    public void setOrder(String orderId, OrderView order) {
        cacheUtil.set("order:" + orderId, order, orderDetailsTtl);
    }

    @Override
    public List<OrderView> getOrderList(String key) {
        return cacheUtil.get("order:list:" + key, List.class);
    }

    @Override
    public void setOrderList(String key, List<OrderView> orders) {
        cacheUtil.set("order:list:" + key, orders, orderListTtl);
    }

    @Override
    public void invalidateOrder(String orderId) {
        cacheUtil.delete("order:" + orderId);
        // Also invalidate lists that might contain this order
        cacheUtil.deletePattern("order:list:*");
    }

    @Override
    public void invalidateOrderLists() {
        cacheUtil.deletePattern("order:list:*");
    }

    // Coupon caching
    @Override
    public CouponView getCoupon(String couponId) {
        return cacheUtil.get("coupon:" + couponId, CouponView.class);
    }

    @Override
    public void setCoupon(String couponId, CouponView coupon) {
        cacheUtil.set("coupon:" + couponId, coupon, couponDetailsTtl);
    }

    @Override
    public List<CouponView> getCouponList(String key) {
        return cacheUtil.get("coupon:list:" + key, List.class);
    }

    @Override
    public void setCouponList(String key, List<CouponView> coupons) {
        cacheUtil.set("coupon:list:" + key, coupons, couponListTtl);
    }

    @Override
    public void invalidateCoupon(String couponId) {
        cacheUtil.delete("coupon:" + couponId);
        // Also invalidate lists that might contain this coupon
        cacheUtil.deletePattern("coupon:list:*");
    }

    @Override
    public void invalidateCouponLists() {
        cacheUtil.deletePattern("coupon:list:*");
    }

    // General cache operations
    @Override
    public void clearAll() {
        cacheUtil.clearAll();
    }

    @Override
    public void clearByPattern(String pattern) {
        cacheUtil.deletePattern(pattern);
    }
}
