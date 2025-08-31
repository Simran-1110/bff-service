package com.nuclei.bff.grpc;

import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.bff.ports.IOrderService;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.order.v1.messages.*;
import com.nuclei.order.v1.services.OrderServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderGrpcClient implements IOrderService {

  private final ManagedChannel orderChannel;

  private OrderServiceGrpc.OrderServiceBlockingStub stub() {
    return OrderServiceGrpc.newBlockingStub(orderChannel);
  }

  @Override
  public OrderView create(OrderView in, String idempotencyKey) {
    try {
      CreateOrderRequest.Builder b = CreateOrderRequest.newBuilder()
          .setUserId(in.getUserId())
          .setShippingAddress(toAddr(in.getShippingAddress()));
      
      if (in.getBillingAddress()!=null) b.setBillingAddress(toAddr(in.getBillingAddress()));
      if (in.getPaymentMethod()!=null) b.setPaymentMethod(PaymentMethod.valueOf(in.getPaymentMethod()));
      if (in.getCurrency()!=null) b.setCurrency(in.getCurrency());
      if (idempotencyKey!=null) b.setIdempotencyKey(idempotencyKey);
      
      // Add coupons if provided
      if (in.getAppliedCoupons() != null && !in.getAppliedCoupons().isEmpty()) {
        b.addAllCoupons(in.getAppliedCoupons());
      }

      for (OrderView.Item it : in.getItems()) {
        RequestOrderItem.Builder ib = RequestOrderItem.newBuilder()
            .setProductId(it.getProductId())
            .setQuantity(it.getQuantity());
        if (it.getMetadata()!=null) ib.putAllMetadata(it.getMetadata());
        b.addItems(ib);
      }
      Order o = stub().createOrder(b.build()).getOrder();
      return OrderView.from(o);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderView get(String orderId, boolean enrich) {
    try {
      Order o = stub().getOrderById(GetOrderByIdRequest.newBuilder().setOrderId(orderId).build()).getOrder();
      return OrderView.from(o); // enrichment happens in facade
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<OrderView> list(Pagination p, String userId, String status, String createdFrom, String createdTo, boolean enrich) {
    try {
      ListOrdersRequest.Builder b = ListOrdersRequest.newBuilder()
          .setPage(p.getPage()).setPageSize(p.getPageSize());
      if (userId!=null) b.setUserId(userId);
      if (status!=null) b.setStatusFilter(OrderStatus.valueOf(status));
      if (createdFrom!=null) b.setCreatedFrom(createdFrom);
      if (createdTo!=null) b.setCreatedTo(createdTo);
      return stub().listOrders(b.build()).getOrdersList().stream().map(OrderView::from).collect(Collectors.toList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderView updateStatus(String orderId, UpdateOrderStatusHttpRequest req) {
    try {
      UpdateOrderStatusRequest.Builder b = UpdateOrderStatusRequest.newBuilder()
          .setOrderId(orderId)
          .setStatus(OrderStatus.valueOf(req.getStatus()));
      if (req.getExpectedVersion()!=null) b.setExpectedVersion(req.getExpectedVersion());
      if (req.getReason()!=null) b.setReason(req.getReason());
      return OrderView.from(stub().updateOrderStatus(b.build()).getOrder());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public OrderView cancel(String orderId, String reason, boolean issueRefund, Long expectedVersion) {
    try {
      CancelOrderRequest.Builder b = CancelOrderRequest.newBuilder().setOrderId(orderId);
      if (reason!=null) b.setReason(reason);
      if (expectedVersion!=null) b.setExpectedVersion(expectedVersion);
      return OrderView.from(stub().cancelOrder(b.build()).getOrder());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  private static Address toAddr(OrderView.Address a) {
    Address.Builder builder = Address.newBuilder()
        .setStreetLine1(a.getStreetLine1())
        .setCity(a.getCity())
        .setState(a.getState())
        .setPostalCode(a.getPostalCode())
        .setCountry(a.getCountry());
    
    if (a.getStreetLine2() != null) {
      builder.setStreetLine2(a.getStreetLine2());
    }
    
    return builder.build();
  }
}
