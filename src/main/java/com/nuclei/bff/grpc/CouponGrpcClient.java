package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.mappers.CouponMapper;
import com.nuclei.bff.services.ICouponService;
import com.nuclei.bff.mappers.GrpcErrorMapper;
import com.nuclei.order.v1.services.CouponServiceGrpc;
import com.nuclei.order.v1.messages.Coupon;
import com.nuclei.order.v1.messages.CreateCouponRequest;
import com.nuclei.order.v1.messages.DeleteCouponRequest;
import com.nuclei.order.v1.messages.DeleteCouponResponse;
import com.nuclei.order.v1.messages.GetCouponByCodeRequest;
import com.nuclei.order.v1.messages.ListCouponsRequest;
import com.nuclei.order.v1.messages.ListCouponsResponse;
import com.nuclei.order.v1.messages.UpdateCouponRequest;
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
    public CouponDto create(final String code, final Double discountPercentage) {
        try {
            final CreateCouponRequest request = couponMapper.toCreateCouponRequest(code, discountPercentage);
            final Coupon coupon = stub().createCoupon(request).getCoupon();
            return couponMapper.toCouponView(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public CouponDto getByCode(final String code) {
        try {
            final GetCouponByCodeRequest request = couponMapper.toGetCouponByCodeRequest(code);
            final Coupon coupon = stub().getCouponByCode(request).getCoupon();
            return couponMapper.toCouponView(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public CouponDto update(final String code, final Double discountPercentage, final Boolean isActive) {
        try {
            final UpdateCouponRequest request = couponMapper.toUpdateCouponRequest(code, discountPercentage, isActive);
            final Coupon coupon = stub().updateCoupon(request).getCoupon();
            return couponMapper.toCouponView(coupon);
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public boolean delete(final String code) {
        try {
            final DeleteCouponRequest request = couponMapper.toDeleteCouponRequest(code);
            final DeleteCouponResponse response = stub().deleteCoupon(request);
            return response.getSuccess();
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }

    @Override
    public List<CouponDto> list(final Pagination p, final Boolean isActive) {
        try {
            final ListCouponsRequest request = couponMapper.toListCouponsRequest(p, isActive);
            final ListCouponsResponse response = stub().listCoupons(request);
            return couponMapper.toCouponViewList(response.getCouponsList());
        } catch (StatusRuntimeException e) {
            throw GrpcErrorMapper.toHttp(e);
        }
    }
}
