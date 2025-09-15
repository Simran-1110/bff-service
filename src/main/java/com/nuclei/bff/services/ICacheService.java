package com.nuclei.bff.services;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.OrderDto;
import com.nuclei.bff.dto.ProductDto;
import com.nuclei.bff.dto.UserDto;

import java.util.List;

public interface ICacheService {

    // Product caching
    ProductDto getProduct(String productId);
    void setProduct(String productId, ProductDto product);
    List<ProductDto> getProductList(String key);
    void setProductList(String key, List<ProductDto> products);
    void invalidateProduct(String productId);
    void invalidateProductLists();

    // User caching
    UserDto getUser(String userId);
    void setUser(String userId, UserDto user);
    List<UserDto> getUserList(String key);
    void setUserList(String key, List<UserDto> users);
    void invalidateUser(String userId);
    void invalidateUserLists();

    // Order caching
    OrderDto getOrder(String orderId);
    void setOrder(String orderId, OrderDto order);
    List<OrderDto> getOrderList(String key);
    void setOrderList(String key, List<OrderDto> orders);
    void invalidateOrder(String orderId);
    void invalidateOrderLists();

    // Coupon caching
    CouponDto getCoupon(String couponId);
    void setCoupon(String couponId, CouponDto coupon);
    List<CouponDto> getCouponList(String key);
    void setCouponList(String key, List<CouponDto> coupons);
    void invalidateCoupon(String couponId);
    void invalidateCouponLists();

    // General cache operations
    void clearAll();
    void clearByPattern(String pattern);
}
