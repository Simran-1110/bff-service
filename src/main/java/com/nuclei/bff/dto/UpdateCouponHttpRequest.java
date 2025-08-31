package com.nuclei.bff.dto;

import lombok.Data;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.DecimalMax;

@Data
public class UpdateCouponHttpRequest {
    @DecimalMin(value = "0.0", inclusive = false)
    @DecimalMax(value = "100.0", inclusive = true)
    private Double discountPercentage;
    
    private Boolean isActive;
}
