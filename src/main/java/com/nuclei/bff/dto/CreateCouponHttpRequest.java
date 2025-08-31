package com.nuclei.bff.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.DecimalMax;

@Data
public class CreateCouponHttpRequest {
    @NotBlank
    private String code;
    
    @DecimalMin(value = "0.0", inclusive = false)
    @DecimalMax(value = "100.0", inclusive = true)
    private Double discountPercentage;
}
