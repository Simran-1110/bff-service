package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.mappers.CouponMapper;
import com.nuclei.bff.ports.ICouponService;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.order.v1.services.CouponServiceGrpc;
import com.nuclei.order.v1.messages.*;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponGrpcClient implements ICouponService {

    private final ManagedChannel orderChannel;
    private final CouponMapper couponMapper;

    private CouponServiceGrpc.CouponServiceBlockingStub stub() {
        return CouponServiceGrpc.newBlockingStub(orderChannel);
    }

    @Override
    public CouponView create(String code, Double discountPercentage) {
        try {
            CreateCouponRequest request = couponMapper.toCreateCouponRequest(code, discountPercentage);
            Coupon coupon = stub().createCoupon(request).getCoupon();
            return couponMapper.toCouponView(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public CouponView getByCode(String code) {
        try {
            GetCouponByCodeRequest request = couponMapper.toGetCouponByCodeRequest(code);
            Coupon coupon = stub().getCouponByCode(request).getCoupon();
            return couponMapper.toCouponView(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public CouponView update(String code, Double discountPercentage, Boolean isActive) {
        try {
            UpdateCouponRequest request = couponMapper.toUpdateCouponRequest(code, discountPercentage, isActive);
            Coupon coupon = stub().updateCoupon(request).getCoupon();
            return couponMapper.toCouponView(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public boolean delete(String code) {
        try {
            DeleteCouponRequest request = couponMapper.toDeleteCouponRequest(code);
            DeleteCouponResponse response = stub().deleteCoupon(request);
            return response.getSuccess();
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public List<CouponView> list(Pagination p, Boolean isActive) {
        try {
            ListCouponsRequest request = couponMapper.toListCouponsRequest(p, isActive);
            ListCouponsResponse response = stub().listCoupons(request);
            return couponMapper.toCouponViewList(response.getCouponsList());
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }
}
