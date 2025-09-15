package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.order.v1.messages.Coupon;
import com.nuclei.order.v1.messages.CreateCouponRequest;
import com.nuclei.order.v1.messages.DeleteCouponRequest;
import com.nuclei.order.v1.messages.GetCouponByCodeRequest;
import com.nuclei.order.v1.messages.ListCouponsRequest;
import com.nuclei.order.v1.messages.UpdateCouponRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CouponMapper {

    /**
     * Maps Coupon gRPC message to CouponDto DTO
     * @param coupon The gRPC Coupon message
     * @return CouponDto DTO object
     */
    public CouponDto toCouponView(final Coupon coupon) {
        final CouponDto view = new CouponDto();
        view.setId(coupon.getId());
        view.setCode(coupon.getCode());
        view.setDiscountPercentage(coupon.getDiscountPercentage());
        view.setIsActive(coupon.getIsActive());
        view.setCreatedAt(coupon.getCreatedAt());
        view.setUpdatedAt(coupon.getUpdatedAt());
        return view;
    }

    /**
     * Maps a list of Coupon gRPC messages to a list of CouponDto DTOs
     * @param coupons The list of gRPC Coupon messages
     * @return List of CouponDto DTO objects
     */
    public List<CouponDto> toCouponViewList(final List<Coupon> coupons) {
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
    public CreateCouponRequest toCreateCouponRequest(final String code,
                                                     final Double discountPercentage) {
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
    public GetCouponByCodeRequest toGetCouponByCodeRequest(final String code) {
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
    public UpdateCouponRequest toUpdateCouponRequest(final String code,
                                                     final Double discountPercentage,
                                                     final Boolean isActive) {
        final UpdateCouponRequest.Builder builder = UpdateCouponRequest.newBuilder()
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
    public DeleteCouponRequest toDeleteCouponRequest(final String code) {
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
    public ListCouponsRequest toListCouponsRequest(final Pagination pagination,
                                                   final Boolean isActive) {
        final ListCouponsRequest.Builder builder = ListCouponsRequest.newBuilder()
                .setPage(pagination.getPage())
                .setPageSize(pagination.getPageSize());
        
        if (isActive != null) {
            builder.setIsActive(isActive);
        }
        
        return builder.build();
    }
}
