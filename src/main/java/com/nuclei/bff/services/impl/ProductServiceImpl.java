package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.ProductDto;
import com.nuclei.bff.services.IProductService;
import com.nuclei.bff.services.ICacheService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ProductServiceImpl {

  private static final String GRPC_DEFAULT_RETRY = "grpc-default";
  private static final String NULL_VALUE = "null";

  private final IProductService productService;
  private final ICacheService cacheService;

  public ProductServiceImpl(final IProductService productService, final ICacheService cacheService) {
    this.productService = productService;
    this.cacheService = cacheService;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public ProductDto create(final ProductDto in) {
    final ProductDto created = productService.create(in);
    // Cache the newly created product
    if (created != null && created.getId() != null) {
      cacheService.setProduct(created.getId(), created);
      // Invalidate product lists as they might have changed
      cacheService.invalidateProductLists();
    }
    return created; 
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public ProductDto get(final String id) {
    // Try to get from cache first
    final ProductDto cached = cacheService.getProduct(id);
    if (cached != null) {
      log.debug("Product cache hit for ID: {}", id);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("Product cache miss for ID: {}", id);
    final ProductDto product = productService.get(id);
    
    // Cache the result if found
    if (product != null) {
      cacheService.setProduct(id, product);
    }
    
    return product; 
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public ProductDto update(final String id, final ProductDto in) {
    final ProductDto updated = productService.update(id, in);
    // Update cache with new data
    if (updated != null) {
      cacheService.setProduct(id, updated);
      // Invalidate product lists as they might have changed
      cacheService.invalidateProductLists();
    }
    return updated; 
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public boolean delete(final String id) { 
    final boolean deleted = productService.delete(id);
    // Remove from cache if deletion was successful
    if (deleted) {
      cacheService.invalidateProduct(id);
    }
    return deleted; 
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public List<ProductDto> list(final Integer page,
                               final Integer size,
                               final Boolean onlyAvailable) {
    // Create cache key based on parameters
    final String cacheKey = String.format("page_%d_size_%d_onlyAvailable_%s", 
        page != null ? page : 1, 
        size != null ? size : 20, 
        onlyAvailable != null ? onlyAvailable : false);
    
    // Try to get from cache first
    final List<ProductDto> cached = cacheService.getProductList(cacheKey);
    if (cached != null) {
      log.debug("Product list cache hit for key: {}", cacheKey);
      return cached;
    }
    
    // If not in cache, get from service
    log.debug("Product list cache miss for key: {}", cacheKey);
    final List<ProductDto> products = productService.list(page, size, onlyAvailable);
    
    // Cache the result if found and not empty
    if (products != null && !products.isEmpty()) {
      cacheService.setProductList(cacheKey, products);
    } else {
      log.debug("Not caching empty product list for key: {}", cacheKey);
    }
    
    return products;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public List<ProductDto> list(final Integer page,
                               final Integer size,
                               final Boolean onlyAvailable,
                               final Double minPrice,
                               final Double maxPrice,
                               final String currency) {
    final String cacheKey = buildProductCacheKey(page, size, onlyAvailable, minPrice, maxPrice, currency);
    
    final List<ProductDto> cached = getCachedProductList(cacheKey);
    if (cached != null) {
      return cached;
    }
    
    final List<ProductDto> products = fetchProductListFromService(page, size, onlyAvailable, minPrice, maxPrice, currency);
    cacheProductListIfNotEmpty(cacheKey, products);
    
    return products;
  }

  private String buildProductCacheKey(final Integer page,
                                      final Integer size,
                                      final Boolean onlyAvailable,
                                      final Double minPrice,
                                      final Double maxPrice,
                                      final String currency) {
    return String.format("page_%d_size_%d_onlyAvailable_%s_minPrice_%s_maxPrice_%s_currency_%s", 
        page != null ? page : 1, 
        size != null ? size : 20, 
        onlyAvailable != null ? onlyAvailable : false,
        minPrice != null ? minPrice : NULL_VALUE,
        maxPrice != null ? maxPrice : NULL_VALUE,
        currency != null ? currency : NULL_VALUE);
  }

  private List<ProductDto> getCachedProductList(final String cacheKey) {
    final List<ProductDto> cached = cacheService.getProductList(cacheKey);
    if (cached != null) {
      log.debug("Product list cache hit for key: {}", cacheKey);
      return cached;
    }
    return null;
  }

  private List<ProductDto> fetchProductListFromService(final Integer page,
                                                       final Integer size,
                                                       final Boolean onlyAvailable,
                                                       final Double minPrice,
                                                       final Double maxPrice,
                                                       final String currency) {
    log.debug("Product list cache miss for key: {}", buildProductCacheKey(page, size, onlyAvailable, minPrice, maxPrice, currency));
    return productService.list(page, size, onlyAvailable, minPrice, maxPrice, currency);
  }

  private void cacheProductListIfNotEmpty(final String cacheKey,
                                          final List<ProductDto> products) {
    if (products != null && !products.isEmpty()) {
      cacheService.setProductList(cacheKey, products);
    } else {
      log.debug("Not caching empty product list for key: {}", cacheKey);
    }
  }
}
