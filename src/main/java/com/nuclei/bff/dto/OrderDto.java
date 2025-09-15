package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDto {

  private String id; // Business order ID in format S-AAAAA-ZZZ-WW (renamed from orderId for consistency)
  private String userId;
  private List<Item> items;

  private MoneyDto subtotal;
  private MoneyDto tax;
  private MoneyDto shipping;
  private MoneyDto discounts;
  private MoneyDto total;

  private String status;         // ORDER_STATUS_*
  private String paymentStatus;  // PAYMENT_STATUS_*
  private String paymentMethod;  // CARD/UPI/...

  private Address shippingAddress;
  private Address billingAddress;

  private List<String> appliedCoupons;
  private String reservationId;
  private String version;
  private String idempotencyKey; // Added for order creation
  private String createdAt;
  private String updatedAt;

  private UserDto user; // enrichment

  @Data @NoArgsConstructor @AllArgsConstructor @Builder
  public static class Address {
    private String streetLine1;
    private String streetLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
  }

  @Data @NoArgsConstructor @AllArgsConstructor @Builder
  public static class Item {
    private String productId;
    private Integer quantity;
    private MoneyDto unitPrice;
    private MoneyDto totalPrice;
    private Map<String,String> metadata;

    private ProductDto product; // enrichment
  }
}
