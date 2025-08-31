package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclei.order.v1.messages.Order;
import com.nuclei.order.v1.messages.OrderItem;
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

  public static OrderView from(Order o) {
    OrderView v = new OrderView();
    v.setId(o.getOrderId()); // Business order ID (S-AAAAA-ZZZ-WW format)
    v.setUserId(o.getUserId());
    List<Item> its = new ArrayList<>();
    for (OrderItem oi : o.getItemsList()) {
      Item it = new Item();
      it.setProductId(oi.getProductId());
      it.setQuantity(oi.getQuantity());
      it.setUnitPrice(oi.getUnitPrice().getAmount()); // Amount in major units
      it.setTotalPrice(oi.getTotalPrice().getAmount()); // Amount in major units
      it.setMetadata(oi.getMetadataMap());
      its.add(it);
    }
    v.setItems(its);
    v.setTotalAmount(o.getTotal().getAmount()); // Amount in major units
    v.setCurrency(o.getTotal().getCurrency());
    v.setStatus(o.getStatus().name());
    v.setPaymentMethod(o.getPaymentMethod().name());
    
    // Shipping address
    if (o.hasShippingAddress()) {
      v.setShippingAddress(Address.builder()
          .streetLine1(o.getShippingAddress().getStreetLine1())
          .streetLine2(o.getShippingAddress().hasStreetLine2() ? o.getShippingAddress().getStreetLine2() : null)
          .city(o.getShippingAddress().getCity())
          .state(o.getShippingAddress().getState())
          .postalCode(o.getShippingAddress().getPostalCode())
          .country(o.getShippingAddress().getCountry())
          .build());
    }
    
    // Billing address (optional)
    if (o.hasBillingAddress()) {
      v.setBillingAddress(Address.builder()
          .streetLine1(o.getBillingAddress().getStreetLine1())
          .streetLine2(o.getBillingAddress().hasStreetLine2() ? o.getBillingAddress().getStreetLine2() : null)
          .city(o.getBillingAddress().getCity())
          .state(o.getBillingAddress().getState())
          .postalCode(o.getBillingAddress().getPostalCode())
          .country(o.getBillingAddress().getCountry())
          .build());
    }
    
    v.setAppliedCoupons(o.getAppliedCouponsList());
    v.setCreatedAt(o.getCreatedAt());
    v.setUpdatedAt(o.getUpdatedAt());
    return v;
  }
}
