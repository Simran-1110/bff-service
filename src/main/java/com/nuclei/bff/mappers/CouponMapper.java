package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.order.v1.messages.Coupon;
import com.nuclei.order.v1.messages.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CouponMapper {

    /**
     * Maps Coupon gRPC message to CouponView DTO
     * @param coupon The gRPC Coupon message
     * @return CouponView DTO object
     */
    public CouponView toCouponView(Coupon coupon) {
        CouponView view = new CouponView();
        view.setId(coupon.getId());
        view.setCode(coupon.getCode());
        view.setDiscountPercentage(coupon.getDiscountPercentage());
        view.setIsActive(coupon.getIsActive());
        view.setCreatedAt(coupon.getCreatedAt());
        view.setUpdatedAt(coupon.getUpdatedAt());
        return view;
    }

    /**
     * Maps a list of Coupon gRPC messages to a list of CouponView DTOs
     * @param coupons The list of gRPC Coupon messages
     * @return List of CouponView DTO objects
     */
    public List<CouponView> toCouponViewList(List<Coupon> coupons) {
        return coupons.stream()
                .map(this::toCouponView)
                .collect(Collectors.toList());
    }

    /**
     * Builds CreateCouponRequest from code and discount percentage
     * @param code The coupon code
     * @param discountPercentage The discount percentage
     * @return CreateCouponRequest object
     */
    public CreateCouponRequest toCreateCouponRequest(String code, Double discountPercentage) {
        return CreateCouponRequest.newBuilder()
                .setCode(code)
                .setDiscountPercentage(discountPercentage)
                .build();
    }

    /**
     * Builds GetCouponByCodeRequest from code
     * @param code The coupon code
     * @return GetCouponByCodeRequest object
     */
    public GetCouponByCodeRequest toGetCouponByCodeRequest(String code) {
        return GetCouponByCodeRequest.newBuilder()
                .setCode(code)
                .build();
    }

    /**
     * Builds UpdateCouponRequest from code, discount percentage, and active status
     * @param code The coupon code
     * @param discountPercentage The discount percentage (optional)
     * @param isActive The active status (optional)
     * @return UpdateCouponRequest object
     */
    public UpdateCouponRequest toUpdateCouponRequest(String code, Double discountPercentage, Boolean isActive) {
        UpdateCouponRequest.Builder builder = UpdateCouponRequest.newBuilder()
                .setCode(code);
        
        if (discountPercentage != null) {
            builder.setDiscountPercentage(discountPercentage);
        }
        if (isActive != null) {
            builder.setIsActive(isActive);
        }
        
        return builder.build();
    }

    /**
     * Builds DeleteCouponRequest from code
     * @param code The coupon code
     * @return DeleteCouponRequest object
     */
    public DeleteCouponRequest toDeleteCouponRequest(String code) {
        return DeleteCouponRequest.newBuilder()
                .setCode(code)
                .build();
    }

    /**
     * Builds ListCouponsRequest from pagination and active status
     * @param pagination The pagination parameters
     * @param isActive The active status filter (optional)
     * @return ListCouponsRequest object
     */
    public ListCouponsRequest toListCouponsRequest(Pagination pagination, Boolean isActive) {
        ListCouponsRequest.Builder builder = ListCouponsRequest.newBuilder()
                .setPage(pagination.getPage())
                .setPageSize(pagination.getPageSize());
        
        if (isActive != null) {
            builder.setIsActive(isActive);
        }
        
        return builder.build();
    }
}
