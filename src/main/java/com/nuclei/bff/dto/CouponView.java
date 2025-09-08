package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CouponView {
    private String id;
    private String code;
    private Double discountPercentage;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;
}
