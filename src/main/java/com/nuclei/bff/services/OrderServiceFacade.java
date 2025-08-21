package com.nuclei.bff.services;

import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.bff.ports.IOrderService;
import com.nuclei.bff.ports.IProductService;
import com.nuclei.bff.ports.IUserService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceFacade {

  private final IOrderService IOrderService;
  private final IUserService IUserService;
  private final IProductService IProductService;

  /** create order then enrich with user + product snapshots for the frontend */
  @Retry(name = "grpc-default")
  public OrderView create(OrderView in, String idempotencyKey, boolean enrich) {
    OrderView created = IOrderService.create(in, idempotencyKey);
    return enrich ? enrich(created) : created;
  }

  @Retry(name = "grpc-default")
  public OrderView get(String orderId, boolean enrich) {
    OrderView o = IOrderService.get(orderId, enrich);
    return enrich ? enrich(o) : o;
  }

  @Retry(name = "grpc-default")
  public List<OrderView> list(Pagination p, String userId, String status, String createdFrom, String createdTo, boolean enrich) {
    List<OrderView> items = IOrderService.list(p, userId, status, createdFrom, createdTo, enrich);
    return enrich ? items.stream().map(this::enrich).collect(Collectors.toList()) : items;
  }

  @Retry(name = "grpc-default")
  public OrderView updateStatus(String orderId, UpdateOrderStatusHttpRequest req, boolean enrich) {
    OrderView o = IOrderService.updateStatus(orderId, req);
    return enrich ? enrich(o) : o;
  }

  @Retry(name = "grpc-default")
  public OrderView cancel(String orderId, String reason, boolean issueRefund, Long expectedVersion, boolean enrich) {
    OrderView o = IOrderService.cancel(orderId, reason, issueRefund, expectedVersion);
    return enrich ? enrich(o) : o;
  }

  /** Simple enrichment: add user + product details for each item */
  private OrderView enrich(OrderView o) {
    if (o.getUserId()!=null) {
      try { o.setUser(IUserService.getById(o.getUserId())); } catch (Exception ignored) {}
    }
    if (o.getItems()!=null) {
      o.getItems().forEach(i -> {
        try { i.setProduct(IProductService.get(i.getProductId())); } catch (Exception ignored) {}
      });
    }
    return o;
  }
}
