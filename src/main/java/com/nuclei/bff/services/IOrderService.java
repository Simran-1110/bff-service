package com.nuclei.bff.services;

import com.nuclei.bff.dto.OrderDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusRequestDto;

import java.util.List;

public interface IOrderService {
  OrderDto create(OrderDto in, String idempotencyKey);
  OrderDto get(String orderId, boolean enrich);
  List<OrderDto> list(Pagination p, String userId, String status, String createdFrom, String createdTo, boolean enrich);
  OrderDto updateStatus(String orderId, UpdateOrderStatusRequestDto req);
  OrderDto cancel(String orderId, String reason, boolean issueRefund, Long expectedVersion);
}
