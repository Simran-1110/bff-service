package com.nuclei.bff.controllers;

import com.nuclei.bff.dto.ProductDto;
import com.nuclei.bff.services.impl.ProductServiceImpl;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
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

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Validated
public class ProductsController {

  private final ProductServiceImpl products;

  @PostMapping
  public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductDto req,
                                           @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.create(req));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProductDto> get(@PathVariable String id,
                                        @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.get(id));
  }

  @PatchMapping("/{id}")
  public ResponseEntity<ProductDto> update(@PathVariable String id,
                                           @RequestBody ProductDto req,
                                           @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    return ResponseEntity.ok(products.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id,
                                     @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    products.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<List<ProductDto>> list(@RequestParam(required=false) Integer page,
                                               @RequestParam(required=false,name="page_size") Integer pageSize,
                                               @RequestParam(required=false,name="only_available") Boolean onlyAvailable,
                                               @RequestParam(required=false,name="min_price") Double minPrice,
                                               @RequestParam(required=false,name="max_price") Double maxPrice,
                                               @RequestParam(required=false,name="currency", defaultValue="INR") String currency,
                                               @RequestHeader(value = "Authorization", required = false) String authz) {
    addLoggingContext(authz);
    
    // If price filters are provided, use the enhanced method
    if (minPrice != null || maxPrice != null) {
      return ResponseEntity.ok(products.list(page, pageSize, onlyAvailable, minPrice, maxPrice, currency));
    } else {
      return ResponseEntity.ok(products.list(page, pageSize, onlyAvailable));
    }
  }

  private void addLoggingContext(String authz) {
    MDC.put("corrId", java.util.UUID.randomUUID().toString());
    if (authz != null) MDC.put("authz", authz);
  }
}
