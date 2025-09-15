package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.OrderDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusRequestDto;
import com.nuclei.bff.mappers.OrderMapper;
import com.nuclei.bff.services.IOrderService;
import com.nuclei.bff.mappers.GrpcErrorMapper;
import com.nuclei.order.v1.messages.CancelOrderRequest;
import com.nuclei.order.v1.messages.CreateOrderRequest;
import com.nuclei.order.v1.messages.GetOrderByIdRequest;
import com.nuclei.order.v1.messages.ListOrdersRequest;
import com.nuclei.order.v1.messages.Order;
import com.nuclei.order.v1.messages.UpdateOrderStatusRequest;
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
  public OrderDto create(final OrderDto in,
                         final String idempotencyKey) {
    try {
      final CreateOrderRequest request = orderMapper.toCreateOrderRequest(in, idempotencyKey);
      final Order o = stub().createOrder(request).getOrder();
      return orderMapper.toOrderView(o);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderDto get(final String orderId,
                      final boolean enrich) {
    try {
      final GetOrderByIdRequest request = orderMapper.toGetOrderByIdRequest(orderId);
      final Order o = stub().getOrderById(request).getOrder();
      return orderMapper.toOrderView(o); // enrichment happens in facade
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<OrderDto> list(final Pagination p,
                             final String userId,
                             final String status,
                             final String createdFrom,
                             final String createdTo,
                             final boolean enrich) {
    try {
      final ListOrdersRequest request = orderMapper.toListOrdersRequest(p, userId, status, createdFrom, createdTo);
      return orderMapper.toOrderViewList(stub().listOrders(request).getOrdersList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderDto updateStatus(final String orderId,
                               final UpdateOrderStatusRequestDto req) {
    try {
      final UpdateOrderStatusRequest request = orderMapper.toUpdateOrderStatusRequest(orderId, req);
      return orderMapper.toOrderView(stub().updateOrderStatus(request).getOrder());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderDto cancel(final String orderId,
                         final String reason,
                         final boolean issueRefund,
                         final Long expectedVersion) {
    try {
      final CancelOrderRequest request = orderMapper.toCancelOrderRequest(orderId, reason, expectedVersion);
      return orderMapper.toOrderView(stub().cancelOrder(request).getOrder());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
