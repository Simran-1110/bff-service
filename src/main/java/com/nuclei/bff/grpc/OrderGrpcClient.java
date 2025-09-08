package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.bff.mappers.OrderMapper;
import com.nuclei.bff.ports.IOrderService;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.order.v1.messages.*;
import com.nuclei.order.v1.services.OrderServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderGrpcClient implements IOrderService {

  private final ManagedChannel orderChannel;
  private final OrderMapper orderMapper;

  private OrderServiceGrpc.OrderServiceBlockingStub stub() {
    return OrderServiceGrpc.newBlockingStub(orderChannel);
  }

  @Override
  public OrderView create(OrderView in, String idempotencyKey) {
    try {
      CreateOrderRequest request = orderMapper.toCreateOrderRequest(in, idempotencyKey);
      Order o = stub().createOrder(request).getOrder();
      return orderMapper.toOrderView(o);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderView get(String orderId, boolean enrich) {
    try {
      GetOrderByIdRequest request = orderMapper.toGetOrderByIdRequest(orderId);
      Order o = stub().getOrderById(request).getOrder();
      return orderMapper.toOrderView(o); // enrichment happens in facade
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<OrderView> list(Pagination p, String userId, String status, String createdFrom, String createdTo, boolean enrich) {
    try {
      ListOrdersRequest request = orderMapper.toListOrdersRequest(p, userId, status, createdFrom, createdTo);
      return orderMapper.toOrderViewList(stub().listOrders(request).getOrdersList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderView updateStatus(String orderId, UpdateOrderStatusHttpRequest req) {
    try {
      UpdateOrderStatusRequest request = orderMapper.toUpdateOrderStatusRequest(orderId, req);
      return orderMapper.toOrderView(stub().updateOrderStatus(request).getOrder());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderView cancel(String orderId, String reason, boolean issueRefund, Long expectedVersion) {
    try {
      CancelOrderRequest request = orderMapper.toCancelOrderRequest(orderId, reason, expectedVersion);
      return orderMapper.toOrderView(stub().cancelOrder(request).getOrder());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
