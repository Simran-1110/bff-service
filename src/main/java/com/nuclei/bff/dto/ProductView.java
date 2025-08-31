package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclei.product.v1.messages.Product;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductView {
  private String id;
  private String name;
  private String description;
  private Double price; // Amount in major units (e.g., dollars, rupees)
  private String currency;
  private Long stockQuantity;
  private String status; // ACTIVE/INACTIVE/DISCONTINUED
  private Long version;
  private String createdAt;
  private String updatedAt;

  public static ProductView from(Product p) {
    ProductView v = new ProductView();
    v.setId(p.getId());
    v.setName(p.getName());
    v.setDescription(p.getDescription());
    v.setPrice(p.getPrice().getAmount()); // Amount is already in major units
    v.setCurrency(p.getPrice().getCurrency());
    v.setStockQuantity(p.getStockQuantity());
    v.setStatus(p.getStatus().name());
    v.setVersion(p.getVersion());
    v.setCreatedAt(p.getCreatedAt());
    v.setUpdatedAt(p.getUpdatedAt());
    return v;
  }
}
