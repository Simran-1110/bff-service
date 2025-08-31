package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.CouponView;
import com.nuclei.bff.dto.CreateCouponHttpRequest;
import com.nuclei.bff.dto.UpdateCouponHttpRequest;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.services.CouponServiceFacade;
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

    private final CouponServiceFacade couponService;

    @PostMapping
    public ResponseEntity<CouponView> create(@Valid @RequestBody CreateCouponHttpRequest req,
                                           @RequestHeader(value = "Authorization", required = true) String authz,
                                           @RequestHeader(value = "user-id", required = true) String userId) {
        addLoggingContext(authz, userId);
        return ResponseEntity.ok(couponService.create(req.getCode(), req.getDiscountPercentage()));
    }

    @GetMapping("/{code}")
    public ResponseEntity<CouponView> getByCode(@PathVariable String code,
                                              @RequestHeader(value = "Authorization", required = false) String authz) {
        addLoggingContext(authz, null);
        return ResponseEntity.ok(couponService.getByCode(code));
    }

    @PatchMapping("/{code}")
    public ResponseEntity<CouponView> update(@PathVariable String code,
                                           @Valid @RequestBody UpdateCouponHttpRequest req,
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
    public ResponseEntity<List<CouponView>> list(@RequestParam(defaultValue = "1") int page,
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
