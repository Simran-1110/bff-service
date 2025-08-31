package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclei.order.v1.messages.Coupon;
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

    public static CouponView from(Coupon c) {
        CouponView v = new CouponView();
        v.setId(c.getId());
        v.setCode(c.getCode());
        v.setDiscountPercentage(c.getDiscountPercentage());
        v.setIsActive(c.getIsActive());
        v.setCreatedAt(c.getCreatedAt());
        v.setUpdatedAt(c.getUpdatedAt());
        return v;
    }
}
