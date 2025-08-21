package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclei.product.v1.messages.Product;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductView {
  private String id;
  private String name;
  private String sku;
  private String description;
  private Long priceMinor;
  private String currency;
  private Integer stockQuantity;
  private String status; // ACTIVE/INACTIVE/DISCONTINUED

  public static ProductView from(Product p) {
    ProductView v = new ProductView();
    v.setId(p.getId());
    v.setName(p.getName());
    v.setDescription(p.getDescription());
    v.setPriceMinor((long)p.getPrice().getAmount());
    v.setCurrency(p.getPrice().getCurrency());
    v.setStockQuantity((int)p.getStockQuantity());
    v.setStatus(p.getStatus().name());
    return v;
  }
}
