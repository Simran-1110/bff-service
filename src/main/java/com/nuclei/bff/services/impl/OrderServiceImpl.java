package com.nuclei.bff.services.impl;

import com.nuclei.bff.dto.*;
import com.nuclei.bff.services.IOrderService;
import com.nuclei.bff.services.IProductService;
import com.nuclei.bff.services.IUserService;
import com.nuclei.bff.services.ICacheService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl {

  private static final String GRPC_DEFAULT_RETRY = "grpc-default";
  private static final String ALL_FILTER = "all";

  private final IOrderService orderService;
  private final IUserService userService;
  private final IProductService productService;
  private final ICacheService cacheService;

  public OrderServiceImpl(final IOrderService orderService, 
                         final IUserService userService, 
                         final IProductService productService, 
                         final ICacheService cacheService) {
    this.orderService = orderService;
    this.userService = userService;
    this.productService = productService;
    this.cacheService = cacheService;
  }

  /** create order then enrich with user + product snapshots for the frontend */
  @Retry(name = GRPC_DEFAULT_RETRY)
  public OrderDto create(final OrderDto in,
                         final String idempotencyKey,
                         final boolean enrich) {
    final OrderDto created = orderService.create(in, idempotencyKey);
    
    // Cache the newly created order
    if (created != null && created.getId() != null) {
      cacheService.setOrder(created.getId(), created);
      // Invalidate order lists as they might have changed
      cacheService.invalidateOrderLists();
    }
    
    return enrich ? enrich(created) : created;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public OrderDto get(final String orderId,
                      final boolean enrich) {
    // Try to get from cache first if not enriching
    if (!enrich) {
      final OrderDto cached = cacheService.getOrder(orderId);
      if (cached != null) {
        log.debug("Order cache hit for ID: {}", orderId);
        return cached;
      }
    }
    
    // If not in cache or enriching, get from service
    log.debug("Order cache miss for ID: {} (enrich: {})", orderId, enrich);
    final OrderDto o = orderService.get(orderId, enrich);
    
    // Cache the result if found (cache the enriched version)
    if (o != null) {
      cacheService.setOrder(orderId, o);
    }
    
    return enrich ? enrich(o) : o;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public List<OrderDto> list(final Pagination p,
                             final String userId,
                             final String status,
                             final String createdFrom,
                             final String createdTo,
                             final boolean enrich) {
    final String cacheKey = buildCacheKey(p, userId, status, createdFrom, createdTo, enrich);
    
    if (!enrich) {
      final List<OrderDto> cached = getCachedOrderList(cacheKey);
      if (cached != null) {
        return cached;
      }
    }
    
    final List<OrderDto> items = fetchOrderListFromService(p, userId, status, createdFrom, createdTo, enrich);
    final List<OrderDto> result = enrich ? enrichOrderList(items) : items;
    
    cacheOrderListIfNotEmpty(cacheKey, result);
    return result;
  }

  private String buildCacheKey(final Pagination p,
                               final String userId,
                               final String status,
                               final String createdFrom,
                               final String createdTo,
                               final boolean enrich) {
    return String.format("page_%d_size_%d_user_%s_status_%s_from_%s_to_%s_enrich_%s", 
        p.getPage(), p.getPageSize(), 
        userId != null ? userId : ALL_FILTER, 
        status != null ? status : ALL_FILTER,
        createdFrom != null ? createdFrom : ALL_FILTER,
        createdTo != null ? createdTo : ALL_FILTER,
        enrich);
  }

  private List<OrderDto> getCachedOrderList(final String cacheKey) {
    final List<OrderDto> cached = cacheService.getOrderList(cacheKey);
    if (cached != null) {
      log.debug("Order list cache hit for key: {}", cacheKey);
      return cached;
    }
    return null;
  }

  private List<OrderDto> fetchOrderListFromService(final Pagination p,
                                                   final String userId,
                                                   final String status,
                                                   final String createdFrom,
                                                   final String createdTo,
                                                   final boolean enrich) {
    log.debug("Order list cache miss for key: {} (enrich: {})", buildCacheKey(p, userId, status, createdFrom, createdTo, enrich), enrich);
    return orderService.list(p, userId, status, createdFrom, createdTo, enrich);
  }

  private List<OrderDto> enrichOrderList(final List<OrderDto> items) {
    return items.stream().map(this::enrich).collect(Collectors.toList());
  }

  private void cacheOrderListIfNotEmpty(final String cacheKey,
                                        final List<OrderDto> result) {
    if (result != null && !result.isEmpty()) {
      cacheService.setOrderList(cacheKey, result);
    } else {
      log.debug("Not caching empty order list for key: {}", cacheKey);
    }
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public OrderDto updateStatus(final String orderId,
                               final UpdateOrderStatusRequestDto req,
                               final boolean enrich) {
    final OrderDto o = orderService.updateStatus(orderId, req);
    
    // Update cache with new data
    if (o != null) {
      cacheService.setOrder(orderId, o);
      // Invalidate order lists as they might have changed
      cacheService.invalidateOrderLists();
    }
    
    return enrich ? enrich(o) : o;
  }

  @Retry(name = GRPC_DEFAULT_RETRY)
  public OrderDto cancel(final String orderId,
                         final String reason,
                         final boolean issueRefund,
                         final Long expectedVersion,
                         final boolean enrich) {
    final OrderDto o = orderService.cancel(orderId, reason, issueRefund, expectedVersion);
    
    // Update cache with new data
    if (o != null) {
      cacheService.setOrder(orderId, o);
      // Invalidate order lists as they might have changed
      cacheService.invalidateOrderLists();
    }
    
    return enrich ? enrich(o) : o;
  }

  /** Simple enrichment: add user + product details for each item */
  private OrderDto enrich(final OrderDto o) {
    if (o.getUserId()!=null) {
      try { 
        // Try to get user from cache first
        final UserDto cachedUser = cacheService.getUser(o.getUserId());
        if (cachedUser != null) {
          o.setUser(cachedUser);
        } else {
          o.setUser(userService.getById(o.getUserId()));
          // Cache the user if found
          if (o.getUser() != null) {
            cacheService.setUser(o.getUserId(), o.getUser());
          }
        }
      } catch (Exception ignored) {} 
    }
    if (o.getItems()!=null) {
      o.getItems().forEach(i -> {
        try { 
          // Try to get product from cache first
          final ProductDto cachedProduct = cacheService.getProduct(i.getProductId());
          if (cachedProduct != null) {
            i.setProduct(cachedProduct);
          } else {
            i.setProduct(productService.get(i.getProductId()));
            // Cache the product if found
            if (i.getProduct() != null) {
              cacheService.setProduct(i.getProductId(), i.getProduct());
            }
          }
        } catch (Exception ignored) {} 
      });
    }
    return o;
  }
}
