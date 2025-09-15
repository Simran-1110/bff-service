package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.CouponDto;
import com.nuclei.bff.dto.CreateCouponRequestDto;
import com.nuclei.bff.dto.UpdateCouponRequestDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.services.impl.CouponServiceImpl;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
@Validated
public class CouponsController {

    private final CouponServiceImpl couponService;

    @PostMapping
    public ResponseEntity<CouponDto> create(@Valid @RequestBody CreateCouponRequestDto req,
                                            @RequestHeader(value = "Authorization", required = true) String authz,
                                            @RequestHeader(value = "user-id", required = true) String userId) {
        addLoggingContext(authz, userId);
        return ResponseEntity.ok(couponService.create(req.getCode(), req.getDiscountPercentage()));
    }

    @GetMapping("/{code}")
    public ResponseEntity<CouponDto> getByCode(@PathVariable String code,
                                               @RequestHeader(value = "Authorization", required = false) String authz) {
        addLoggingContext(authz, null);
        return ResponseEntity.ok(couponService.getByCode(code));
    }

    @PatchMapping("/{code}")
    public ResponseEntity<CouponDto> update(@PathVariable String code,
                                            @Valid @RequestBody UpdateCouponRequestDto req,
                                            @RequestHeader(value = "Authorization", required = true) String authz,
                                            @RequestHeader(value = "user-id", required = true) String userId) {
        addLoggingContext(authz, userId);
        return ResponseEntity.ok(couponService.update(code, req.getDiscountPercentage(), req.getIsActive()));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code,
                                     @RequestHeader(value = "Authorization", required = true) String authz,
                                     @RequestHeader(value = "user-id", required = true) String userId) {
        addLoggingContext(authz, userId);
        couponService.delete(code);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<CouponDto>> list(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(name = "page_size", defaultValue = "20") int pageSize,
                                                @RequestParam(required = false) Boolean isActive,
                                                @RequestHeader(value = "Authorization", required = false) String authz) {
        addLoggingContext(authz, null);
        return ResponseEntity.ok(couponService.list(new Pagination(page, pageSize), isActive));
    }

    private void addLoggingContext(String authz, String userId) {
        MDC.put("corrId", UUID.randomUUID().toString());
        if (authz != null) MDC.put("authz", authz);
        if (userId != null) MDC.put("userId", userId);
    }
}
