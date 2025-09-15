package com.nuclei.bff.services;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.Pagination;
import java.util.List;

public interface ICouponService {
    CouponDto create(String code, Double discountPercentage);
    CouponDto getByCode(String code);
    CouponDto update(String code, Double discountPercentage, Boolean isActive);
    boolean delete(String code);
    List<CouponDto> list(Pagination p, Boolean isActive);
}
