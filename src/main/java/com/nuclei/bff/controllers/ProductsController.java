package com.nuclei.bff.controllers;

import com.nuclei.bff.services.ProductServiceFacade;
import com.nuclei.bff.dto.ProductView;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Validated
public class ProductsController {

  private final ProductServiceFacade products;

  @PostMapping
  public ResponseEntity<ProductView> create(@Valid @RequestBody ProductView req, @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.create(req));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProductView> get(@PathVariable String id, @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.get(id));
  }

  @PatchMapping("/{id}")
  public ResponseEntity<ProductView> update(@PathVariable String id, @RequestBody ProductView req, @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id, @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    products.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<List<ProductView>> list(@RequestParam(required=false) Integer page,
                                                @RequestParam(required=false,name="page_size") Integer pageSize,
                                                @RequestParam(required=false,name="only_available") Boolean onlyAvailable,
                                                @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.list(page, pageSize, onlyAvailable));
  }

  private void addLoggingContext(String authz) {
    MDC.put("corrId", java.util.UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
  }
}
