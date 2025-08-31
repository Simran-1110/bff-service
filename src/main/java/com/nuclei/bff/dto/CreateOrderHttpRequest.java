package com.nuclei.bff.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import java.util.List;
import java.util.Map;

@Data
public class CreateOrderHttpRequest {

  @Data
  public static class Item {
    @NotBlank private String productId;
    @Positive private int quantity;
    private Map<String,String> metadata;
  }

  @Data
  public static class Address {
    @NotBlank private String streetLine1;
    private String streetLine2;
    @NotBlank private String city;
    @NotBlank private String state;
    @NotBlank private String postalCode;
    @NotBlank private String country;
  }

  @NotEmpty private List<Item> items;
  @NotBlank private String currency; // e.g., "INR"
  @NotBlank private String paymentMethod; // CARD/UPI/...
  
  // Shipping address (required)
  @NotBlank private String shippingStreetLine1;
  private String shippingStreetLine2;
  @NotBlank private String shippingCity;
  @NotBlank private String shippingState;
  @NotBlank private String shippingPostalCode;
  @NotBlank private String shippingCountry;
  
  // Billing address (optional - if not provided, will use shipping address)
  private String billingStreetLine1;
  private String billingStreetLine2;
  private String billingCity;
  private String billingState;
  private String billingPostalCode;
  private String billingCountry;

  // Optional fields
  private String idempotencyKey;
  private List<String> coupons; // Coupon codes to apply
}
