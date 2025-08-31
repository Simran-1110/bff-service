package com.nuclei.bff.services;

import com.nuclei.bff.dto.ProductView;
import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.CouponView;

import java.util.List;

public interface ICacheService {

    // Product caching
    ProductView getProduct(String productId);
    void setProduct(String productId, ProductView product);
    List<ProductView> getProductList(String key);
    void setProductList(String key, List<ProductView> products);
    void invalidateProduct(String productId);
    void invalidateProductLists();

    // User caching
    UserView getUser(String userId);
    void setUser(String userId, UserView user);
    List<UserView> getUserList(String key);
    void setUserList(String key, List<UserView> users);
    void invalidateUser(String userId);
    void invalidateUserLists();

    // Order caching
    OrderView getOrder(String orderId);
    void setOrder(String orderId, OrderView order);
    List<OrderView> getOrderList(String key);
    void setOrderList(String key, List<OrderView> orders);
    void invalidateOrder(String orderId);
    void invalidateOrderLists();

    // Coupon caching
    CouponView getCoupon(String couponId);
    void setCoupon(String couponId, CouponView coupon);
    List<CouponView> getCouponList(String key);
    void setCouponList(String key, List<CouponView> coupons);
    void invalidateCoupon(String couponId);
    void invalidateCouponLists();

    // General cache operations
    void clearAll();
    void clearByPattern(String pattern);
}
