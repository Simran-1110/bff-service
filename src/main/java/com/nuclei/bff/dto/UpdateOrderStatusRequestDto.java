package com.nuclei.bff.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UpdateOrderStatusRequestDto {
  @NotBlank private String status; // ORDER_STATUS_* enum name
  private String reason;
  private Long expectedVersion;
}
