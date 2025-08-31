package com.nuclei.bff.services;

import com.nuclei.bff.ports.IProductService;
import com.nuclei.bff.dto.ProductView;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceFacade {

  private final IProductService IProductService;
  private final ICacheService cacheService;

  @Retry(name = "grpc-default")
  public ProductView create(ProductView in) { 
    ProductView created = IProductService.create(in);
    // Cache the newly created product
    if (created != null && created.getId() != null) {
      cacheService.setProduct(created.getId(), created);
      // Invalidate product lists as they might have changed
      cacheService.invalidateProductLists();
    }
    return created; 
  }

  @Retry(name = "grpc-default")
  public ProductView get(String id) { 
    // Try to get from cache first
    ProductView cached = cacheService.getProduct(id);
    if (cached != null) {
      log.debug("Product cache hit for ID: {}", id);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("Product cache miss for ID: {}", id);
    ProductView product = IProductService.get(id);
    
    // Cache the result if found
    if (product != null) {
      cacheService.setProduct(id, product);
    }
    
    return product; 
  }

  @Retry(name = "grpc-default")
  public ProductView update(String id, ProductView in) { 
    ProductView updated = IProductService.update(id, in);
    // Update cache with new data
    if (updated != null) {
      cacheService.setProduct(id, updated);
      // Invalidate product lists as they might have changed
      cacheService.invalidateProductLists();
    }
    return updated; 
  }

  @Retry(name = "grpc-default")
  public boolean delete(String id) { 
    boolean deleted = IProductService.delete(id);
    // Remove from cache if deletion was successful
    if (deleted) {
      cacheService.invalidateProduct(id);
    }
    return deleted; 
  }

  @Retry(name = "grpc-default")
  public List<ProductView> list(Integer page, Integer size, Boolean onlyAvailable) {
    // Create cache key based on parameters
    String cacheKey = String.format("page_%d_size_%d_onlyAvailable_%s", 
        page != null ? page : 1, 
        size != null ? size : 20, 
        onlyAvailable != null ? onlyAvailable : false);
    
    // Try to get from cache first
    List<ProductView> cached = cacheService.getProductList(cacheKey);
    if (cached != null) {
      log.debug("Product list cache hit for key: {}", cacheKey);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("Product list cache miss for key: {}", cacheKey);
    List<ProductView> products = IProductService.list(page, size, onlyAvailable);
    
    // Cache the result if found
    if (products != null && !products.isEmpty()) {
      cacheService.setProductList(cacheKey, products);
    }
    
    return products;
  }
}
