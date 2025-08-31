package com.nuclei.bff.services;

import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.bff.ports.IOrderService;
import com.nuclei.bff.ports.IProductService;
import com.nuclei.bff.ports.IUserService;
import com.nuclei.bff.services.ICacheService;
import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.ProductView;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceFacade {

  private final IOrderService IOrderService;
  private final IUserService IUserService;
  private final IProductService IProductService;
  private final ICacheService cacheService;

  /** create order then enrich with user + product snapshots for the frontend */
  @Retry(name = "grpc-default")
  public OrderView create(OrderView in, String idempotencyKey, boolean enrich) {
    OrderView created = IOrderService.create(in, idempotencyKey);
    
    // Cache the newly created order
    if (created != null && created.getId() != null) {
      cacheService.setOrder(created.getId(), created);
      // Invalidate order lists as they might have changed
      cacheService.invalidateOrderLists();
    }
    
    return enrich ? enrich(created) : created;
  }

  @Retry(name = "grpc-default")
  public OrderView get(String orderId, boolean enrich) {
    // Try to get from cache first if not enriching
    if (!enrich) {
      OrderView cached = cacheService.getOrder(orderId);
      if (cached != null) {
        log.debug("Order cache hit for ID: {}", orderId);
        return cached;
      }
    }
    
    // If not in cache or enriching, get from service
    log.debug("Order cache miss for ID: {} (enrich: {})", orderId, enrich);
    OrderView o = IOrderService.get(orderId, enrich);
    
    // Cache the result if found (cache the enriched version)
    if (o != null) {
      cacheService.setOrder(orderId, o);
    }
    
    return enrich ? enrich(o) : o;
  }

  @Retry(name = "grpc-default")
  public List<OrderView> list(Pagination p, String userId, String status, String createdFrom, String createdTo, boolean enrich) {
    // Create cache key based on parameters
    String cacheKey = String.format("page_%d_size_%d_user_%s_status_%s_from_%s_to_%s_enrich_%s", 
        p.getPage(), p.getPageSize(), 
        userId != null ? userId : "all", 
        status != null ? status : "all",
        createdFrom != null ? createdFrom : "all",
        createdTo != null ? createdTo : "all",
        enrich);
    
    // Try to get from cache first if not enriching
    if (!enrich) {
      List<OrderView> cached = cacheService.getOrderList(cacheKey);
      if (cached != null) {
        log.debug("Order list cache hit for key: {}", cacheKey);
        return cached;
      }
    }
    
    // If not in cache or enriching, get from service
    log.debug("Order list cache miss for key: {} (enrich: {})", cacheKey, enrich);
    List<OrderView> items = IOrderService.list(p, userId, status, createdFrom, createdTo, enrich);
    
    List<OrderView> result = enrich ? items.stream().map(this::enrich).collect(Collectors.toList()) : items;
    
    // Cache the result if found (cache the enriched version)
    if (result != null && !result.isEmpty()) {
      cacheService.setOrderList(cacheKey, result);
    }
    
    return result;
  }

  @Retry(name = "grpc-default")
  public OrderView updateStatus(String orderId, UpdateOrderStatusHttpRequest req, boolean enrich) {
    OrderView o = IOrderService.updateStatus(orderId, req);
    
    // Update cache with new data
    if (o != null) {
      cacheService.setOrder(orderId, o);
      // Invalidate order lists as they might have changed
      cacheService.invalidateOrderLists();
    }
    
    return enrich ? enrich(o) : o;
  }

  @Retry(name = "grpc-default")
  public OrderView cancel(String orderId, String reason, boolean issueRefund, Long expectedVersion, boolean enrich) {
    OrderView o = IOrderService.cancel(orderId, reason, issueRefund, expectedVersion);
    
    // Update cache with new data
    if (o != null) {
      cacheService.setOrder(orderId, o);
      // Invalidate order lists as they might have changed
      cacheService.invalidateOrderLists();
    }
    
    return enrich ? enrich(o) : o;
  }

  /** Simple enrichment: add user + product details for each item */
  private OrderView enrich(OrderView o) {
    if (o.getUserId()!=null) {
      try { 
        // Try to get user from cache first
        UserView cachedUser = cacheService.getUser(o.getUserId());
        if (cachedUser != null) {
          o.setUser(cachedUser);
        } else {
          o.setUser(IUserService.getById(o.getUserId()));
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
          ProductView cachedProduct = cacheService.getProduct(i.getProductId());
          if (cachedProduct != null) {
            i.setProduct(cachedProduct);
          } else {
            i.setProduct(IProductService.get(i.getProductId()));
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
