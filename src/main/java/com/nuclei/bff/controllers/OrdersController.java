package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.CreateOrderRequestDto;
import com.nuclei.bff.dto.OrderDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusRequestDto;
import com.nuclei.bff.mappers.OrderMapper;
import com.nuclei.bff.services.impl.OrderServiceImpl;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrdersController {

  private final OrderServiceImpl orders;
  private final OrderMapper orderMapper;

  @PostMapping
  public ResponseEntity<OrderDto> create(@Valid @RequestBody CreateOrderRequestDto req,
                                         @RequestParam(defaultValue = "true") boolean enrich,
                                         @RequestHeader(value = "Idempotency-Key", required = false) String idemHeader,
                                         @RequestHeader(value = "Authorization", required = true) String authz,
                                         @RequestHeader(value = "user-id", required = true) String userId) {
    addLoggingContext(authz, userId);
    
    OrderDto order = orderMapper.toOrderView(req, userId);
    return ResponseEntity.ok(orders.create(order, idemHeader, enrich));
  }

  @GetMapping("/{orderId}")
  public ResponseEntity<OrderDto> get(@PathVariable String orderId,
                                      @RequestParam(defaultValue = "true") boolean enrich,
                                      @RequestHeader(value = "Authorization", required = false) String authz,
                                      @RequestHeader(value = "user-id", required = false) String userId) {
    addLoggingContext(authz, userId);
    return ResponseEntity.ok(orders.get(orderId, enrich));
  }

  @GetMapping
  public ResponseEntity<List<OrderDto>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(name = "page_size", defaultValue = "20") int pageSize,
                                             @RequestParam(required = false) String userId,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) String createdFrom,
                                             @RequestParam(required = false) String createdTo,
                                             @RequestParam(defaultValue = "true") boolean enrich,
                                             @RequestHeader(value = "Authorization", required = false) String authz,
                                             @RequestHeader(value = "user-id", required = false) String headerUserId) {
    addLoggingContext(authz, headerUserId);
    return ResponseEntity.ok(orders.list(new Pagination(page, pageSize), userId, status, createdFrom, createdTo, enrich));
  }

  @PatchMapping("/{orderId}/status")
  public ResponseEntity<OrderDto> updateStatus(@PathVariable String orderId,
                                               @Valid @RequestBody UpdateOrderStatusRequestDto req,
                                               @RequestParam(defaultValue = "true") boolean enrich,
                                               @RequestHeader(value = "Authorization", required = true) String authz,
                                               @RequestHeader(value = "user-id", required = true) String userId) {
    addLoggingContext(authz, userId);
    return ResponseEntity.ok(orders.updateStatus(orderId, req, enrich));
  }

  @PostMapping("/{orderId}/cancel")
  public ResponseEntity<OrderDto> cancel(@PathVariable String orderId,
                                         @RequestParam(required = false) String reason,
                                         @RequestParam(defaultValue = "false") boolean issueRefund,
                                         @RequestParam(required = false) Long expectedVersion,
                                         @RequestParam(defaultValue = "true") boolean enrich,
                                         @RequestHeader(value = "Authorization", required = true) String authz,
                                         @RequestHeader(value = "user-id", required = true) String userId) {
    addLoggingContext(authz, userId);
    return ResponseEntity.ok(orders.cancel(orderId, reason, issueRefund, expectedVersion, enrich));
  }

  private void addLoggingContext(String authz, String userId) {
    MDC.put("corrId", UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
    if (userId != null) MDC.put("userId", userId);
  }
}
