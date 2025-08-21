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

  @NotBlank private String userId;
  @NotEmpty private List<Item> items;
  @NotBlank private String currency; // e.g., "INR"
  @NotBlank private String paymentMethod; // CARD/UPI/...
  @NotBlank private String shippingStreetLine1;
  @NotBlank private String shippingCity;
  @NotBlank private String shippingState;
  @NotBlank private String shippingPostalCode;
  @NotBlank private String shippingCountry;

  // optional
  private String idempotencyKey;
}
