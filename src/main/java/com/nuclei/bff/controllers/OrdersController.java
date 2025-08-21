package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.CreateOrderHttpRequest;
import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.bff.services.OrderServiceFacade;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrdersController {

  private final OrderServiceFacade orders;

  @PostMapping
  public ResponseEntity<OrderView> create(@Valid @RequestBody CreateOrderHttpRequest req,
                                          @RequestParam(defaultValue = "true") boolean enrich,
                                          @RequestHeader(value = "Idempotency-Key", required = false) String idemHeader,
                                          @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    String idem = req.getIdempotencyKey()!=null?req.getIdempotencyKey():idemHeader;
    OrderView in = new OrderView();
    in.setUserId(req.getUserId());
    in.setCurrency(req.getCurrency());
    in.setPaymentMethod(req.getPaymentMethod());
    OrderView.Address ship = new OrderView.Address(req.getShippingStreetLine1(), req.getShippingCity(), req.getShippingState(), req.getShippingPostalCode(), req.getShippingCountry());
    in.setShippingAddress(ship);
    in.setItems(req.getItems().stream().map(i -> {
      OrderView.Item t = new OrderView.Item();
      t.setProductId(i.getProductId());
      t.setQuantity(i.getQuantity());
      t.setMetadata(i.getMetadata());
      return t;
    }).collect(Collectors.toList()));
    return ResponseEntity.ok(orders.create(in, idem, enrich));
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderView> get(@PathVariable String id,
                                       @RequestParam(defaultValue = "true") boolean enrich,
                                       @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(orders.get(id, enrich));
  }

  @GetMapping
  public ResponseEntity<java.util.List<OrderView>> list(@RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(name="page_size", defaultValue = "20") int pageSize,
                                                        @RequestParam(required=false) String user_id,
                                                        @RequestParam(required=false) String status,
                                                        @RequestParam(required=false) String created_from,
                                                        @RequestParam(required=false) String created_to,
                                                        @RequestParam(defaultValue = "true") boolean enrich,
                                                        @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(orders.list(new Pagination(page, pageSize), user_id, status, created_from, created_to, enrich));
  }

  @PatchMapping("/{id}/status")
  public ResponseEntity<OrderView> updateStatus(@PathVariable String id,
                                                @Valid @RequestBody UpdateOrderStatusHttpRequest req,
                                                @RequestParam(defaultValue = "true") boolean enrich,
                                                @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(orders.updateStatus(id, req, enrich));
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<OrderView> cancel(@PathVariable String id,
                                          @RequestParam(required=false) String reason,
                                          @RequestParam(name="issue_refund", defaultValue = "true") boolean issueRefund,
                                          @RequestParam(name="expected_version", required=false) Long expectedVersion,
                                          @RequestParam(defaultValue = "true") boolean enrich,
                                          @RequestHeader(value = "Authorization", required = false) String authz) {
    decorateMDC(authz);
    return ResponseEntity.ok(orders.cancel(id, reason, issueRefund, expectedVersion, enrich));
  }

  private void decorateMDC(String authz) {
    MDC.put("corrId", UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
  }
}
