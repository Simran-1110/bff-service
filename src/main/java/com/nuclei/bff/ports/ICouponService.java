package com.nuclei.bff.ports;

import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.dto.Pagination;
import java.util.List;

public interface ICouponService {
    CouponView create(String code, Double discountPercentage);
    CouponView getByCode(String code);
    CouponView update(String code, Double discountPercentage, Boolean isActive);
    boolean delete(String code);
    List<CouponView> list(Pagination p, Boolean isActive);
}
