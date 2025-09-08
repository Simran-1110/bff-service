package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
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
}
