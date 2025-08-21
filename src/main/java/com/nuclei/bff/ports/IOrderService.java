package com.nuclei.bff.ports;

import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;

import java.util.List;

public interface IOrderService {
  OrderView create(OrderView in, String idempotencyKey);
  OrderView get(String orderId, boolean enrich);
  List<OrderView> list(Pagination p, String userId, String status, String createdFrom, String createdTo, boolean enrich);
  OrderView updateStatus(String orderId, UpdateOrderStatusHttpRequest req);
  OrderView cancel(String orderId, String reason, boolean issueRefund, Long expectedVersion);
}
