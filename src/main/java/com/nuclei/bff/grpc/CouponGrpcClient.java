package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.ports.ICouponService;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.order.v1.services.CouponServiceGrpc;
import com.nuclei.order.v1.services.*;
import com.nuclei.order.v1.messages.*;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponGrpcClient implements ICouponService {

    private final ManagedChannel orderChannel;

    private CouponServiceGrpc.CouponServiceBlockingStub stub() {
        return CouponServiceGrpc.newBlockingStub(orderChannel);
    }

    @Override
    public CouponView create(String code, Double discountPercentage) {
        try {
            CreateCouponRequest request = CreateCouponRequest.newBuilder()
                    .setCode(code)
                    .setDiscountPercentage(discountPercentage)
                    .build();
            
            Coupon coupon = stub().createCoupon(request).getCoupon();
            return CouponView.from(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public CouponView getByCode(String code) {
        try {
            GetCouponByCodeRequest request = GetCouponByCodeRequest.newBuilder()
                    .setCode(code)
                    .build();
            
            Coupon coupon = stub().getCouponByCode(request).getCoupon();
            return CouponView.from(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public CouponView update(String code, Double discountPercentage, Boolean isActive) {
        try {
            UpdateCouponRequest.Builder builder = UpdateCouponRequest.newBuilder()
                    .setCode(code);
            
            if (discountPercentage != null) {
                builder.setDiscountPercentage(discountPercentage);
            }
            if (isActive != null) {
                builder.setIsActive(isActive);
            }
            
            Coupon coupon = stub().updateCoupon(builder.build()).getCoupon();
            return CouponView.from(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public boolean delete(String code) {
        try {
            DeleteCouponRequest request = DeleteCouponRequest.newBuilder()
                    .setCode(code)
                    .build();
            
            DeleteCouponResponse response = stub().deleteCoupon(request);
            return response.getSuccess();
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public List<CouponView> list(Pagination p, Boolean isActive) {
        try {
            ListCouponsRequest.Builder builder = ListCouponsRequest.newBuilder()
                    .setPage(p.getPage())
                    .setPageSize(p.getPageSize());
            
            if (isActive != null) {
                builder.setIsActive(isActive);
            }
            
            ListCouponsResponse response = stub().listCoupons(builder.build());
            return response.getCouponsList().stream()
                    .map(CouponView::from)
                    .collect(Collectors.toList());
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }
}
