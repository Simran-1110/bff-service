package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.CreateOrderHttpRequest;
import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.bff.mappers.OrderMapper;
import com.nuclei.bff.services.OrderServiceFacade;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrdersController {

  private final OrderServiceFacade orders;
  private final OrderMapper orderMapper;

  @PostMapping
  public ResponseEntity<OrderView> create(@Valid @RequestBody CreateOrderHttpRequest req,
                                          @RequestParam(defaultValue = "true") boolean enrich,
                                          @RequestHeader(value = "Idempotency-Key", required = false) String idemHeader,
                                          @RequestHeader(value = "Authorization", required = true) String authz,
                                          @RequestHeader(value = "user-id", required = true) String userId) {
    addLoggingContext(authz, userId);
    
    OrderView orderView = orderMapper.toOrderView(req, userId);
    return ResponseEntity.ok(orders.create(orderView, idemHeader, enrich));
  }

  @GetMapping("/{orderId}")
  public ResponseEntity<OrderView> get(@PathVariable String orderId,
                                       @RequestParam(defaultValue = "true") boolean enrich,
                                       @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz, null);
    return ResponseEntity.ok(orders.get(orderId, enrich));
  }

  @GetMapping
  public ResponseEntity<List<OrderView>> list(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(name = "page_size", defaultValue = "20") int pageSize,
                                              @RequestParam(required = false) String userId,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String createdFrom,
                                              @RequestParam(required = false) String createdTo,
                                              @RequestParam(defaultValue = "true") boolean enrich,
                                              @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz, null);
    return ResponseEntity.ok(orders.list(new Pagination(page, pageSize), userId, status, createdFrom, createdTo, enrich));
  }

  @PatchMapping("/{orderId}/status")
  public ResponseEntity<OrderView> updateStatus(@PathVariable String orderId,
                                               @Valid @RequestBody UpdateOrderStatusHttpRequest req,
                                               @RequestParam(defaultValue = "true") boolean enrich,
                                               @RequestHeader(value = "Authorization", required = true) String authz,
                                               @RequestHeader(value = "user-id", required = true) String userId) {
    addLoggingContext(authz, userId);
    return ResponseEntity.ok(orders.updateStatus(orderId, req, enrich));
  }

  @PostMapping("/{orderId}/cancel")
  public ResponseEntity<OrderView> cancel(@PathVariable String orderId,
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
