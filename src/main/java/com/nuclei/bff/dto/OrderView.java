package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderView {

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
    private Double unitPrice; // Amount in major units (e.g., dollars, rupees)
    private Double totalPrice; // Amount in major units (e.g., dollars, rupees)
    private Map<String,String> metadata;

    private ProductView product; // enrichment
  }

  private String id; // Business order ID in format S-AAAAA-ZZZ-WW (renamed from orderId for consistency)
  private String userId;
  private List<Item> items;

  private Double totalAmount; // Amount in major units (renamed from total for clarity)
  private String currency;

  private String status;         // ORDER_STATUS_*
  private String paymentMethod;  // CARD/UPI/...

  private Address shippingAddress;
  private Address billingAddress;

  private List<String> appliedCoupons;
  private String idempotencyKey; // Added for order creation
  private String createdAt;
  private String updatedAt;

  private UserView user; // enrichment
}
