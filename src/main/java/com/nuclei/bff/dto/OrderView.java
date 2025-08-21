package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclei.order.v1.messages.Money;
import com.nuclei.order.v1.messages.Order;
import com.nuclei.order.v1.messages.OrderItem;
import lombok.*;

import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderView {

  @Data @NoArgsConstructor @AllArgsConstructor
  public static class Address {
    private String streetLine1;
    private String city;
    private String state;
    private String postalCode;
    private String country;
  }

  @Data @NoArgsConstructor @AllArgsConstructor
  public static class Item {
    private String productId;
    private String sku;
    private String name;
    private Integer quantity;
    private Long unitPriceMinor;
    private Long totalPriceMinor;
    private Map<String,String> metadata;

    private ProductView product; // enrichment
  }

  private String orderId;
  private String userId;
  private List<Item> items;

  private Long subtotalMinor;
  private Long taxMinor;
  private Long shippingMinor;
  private Long discountsMinor;
  private Long totalMinor;
  private String currency;

  private String status;         // ORDER_STATUS_*
  private String paymentStatus;  // PAYMENT_STATUS_*
  private String paymentMethod;  // CARD/UPI/...

  private Address shippingAddress;
  private Address billingAddress;

  private List<String> appliedCoupons;
  private String reservationId;
  private Long version;
  private String createdAt;
  private String updatedAt;

  private UserView user; // enrichment

  public static OrderView from(Order o) {
    OrderView v = new OrderView();
    v.setOrderId(o.getOrderId());
    v.setUserId(o.getUserId());
    List<Item> its = new ArrayList<>();
    for (OrderItem oi : o.getItemsList()) {
      Item it = new Item();
      it.setProductId(oi.getProductId());
      it.setQuantity(oi.getQuantity());
      it.setUnitPriceMinor(toMinor(oi.getUnitPrice()));
      it.setTotalPriceMinor(toMinor(oi.getTotalPrice()));
      it.setMetadata(oi.getMetadataMap());
      its.add(it);
    }
    v.setItems(its);
    v.setSubtotalMinor(toMinor(o.getSubtotal()));
    v.setTaxMinor(toMinor(o.getTax()));
    v.setShippingMinor(toMinor(o.getShipping()));
    v.setDiscountsMinor(toMinor(o.getDiscounts()));
    v.setTotalMinor(toMinor(o.getTotal()));
    v.setCurrency(o.getTotal().getCurrency());
    v.setStatus(o.getStatus().name());
    v.setPaymentStatus(o.getPaymentStatus().name());
    v.setPaymentMethod(o.getPaymentMethod().name());
    v.setShippingAddress(new Address(o.getShippingAddress().getStreetLine1(),
        o.getShippingAddress().getCity(), o.getShippingAddress().getState(),
        o.getShippingAddress().getPostalCode(), o.getShippingAddress().getCountry()));
    if (o.hasBillingAddress()) {
      v.setBillingAddress(new Address(o.getBillingAddress().getStreetLine1(),
          o.getBillingAddress().getCity(), o.getBillingAddress().getState(),
          o.getBillingAddress().getPostalCode(), o.getBillingAddress().getCountry()));
    }
    v.setAppliedCoupons(o.getAppliedCouponsList());
    v.setReservationId(o.hasReservationId()?o.getReservationId():null);
    v.setVersion(o.getVersion());
    v.setCreatedAt(o.getCreatedAt());
    v.setUpdatedAt(o.getUpdatedAt());
    return v;
  }

  private static Long toMinor(Money m) {
    if (m == null) return null;
    // order proto uses double in Money.amount; we round safely to minor units
    return Math.round(m.getAmount());
  }
}
