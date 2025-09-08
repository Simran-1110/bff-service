package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.CreateOrderHttpRequest;
import com.nuclei.bff.dto.OrderView;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusHttpRequest;
import com.nuclei.order.v1.messages.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    /**
     * Maps CreateOrderHttpRequest to OrderView
     * @param request The HTTP request containing order creation data
     * @param userId The user ID for the order
     * @return OrderView object ready for order creation
     */
    public OrderView toOrderView(CreateOrderHttpRequest request, String userId) {
        OrderView.Address shippingAddress = buildShippingAddress(request);
        OrderView.Address billingAddress = buildBillingAddress(request, shippingAddress);
        
        return OrderView.builder()
                .userId(userId)
                .items(mapOrderItems(request))
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .shippingAddress(shippingAddress)
                .billingAddress(billingAddress)
                .idempotencyKey(request.getIdempotencyKey())
                .appliedCoupons(request.getCoupons())
                .build();
    }

    /**
     * Maps Order gRPC message to OrderView DTO
     * @param order The gRPC Order message
     * @return OrderView DTO object
     */
    public OrderView toOrderView(Order order) {
        OrderView view = new OrderView();
        view.setId(order.getOrderId()); // Business order ID (S-AAAAA-ZZZ-WW format)
        view.setUserId(order.getUserId());
        
        List<OrderView.Item> items = new ArrayList<>();
        for (OrderItem orderItem : order.getItemsList()) {
            OrderView.Item item = new OrderView.Item();
            item.setProductId(orderItem.getProductId());
            item.setQuantity(orderItem.getQuantity());
            item.setUnitPrice(orderItem.getUnitPrice().getAmount()); // Amount in major units
            item.setTotalPrice(orderItem.getTotalPrice().getAmount()); // Amount in major units
            item.setMetadata(orderItem.getMetadataMap());
            items.add(item);
        }
        view.setItems(items);
        
        view.setTotalAmount(order.getTotal().getAmount()); // Amount in major units
        view.setCurrency(order.getTotal().getCurrency());
        view.setStatus(order.getStatus().name());
        view.setPaymentMethod(order.getPaymentMethod().name());
        
        // Shipping address
        if (order.hasShippingAddress()) {
            view.setShippingAddress(OrderView.Address.builder()
                    .streetLine1(order.getShippingAddress().getStreetLine1())
                    .streetLine2(order.getShippingAddress().hasStreetLine2() ? order.getShippingAddress().getStreetLine2() : null)
                    .city(order.getShippingAddress().getCity())
                    .state(order.getShippingAddress().getState())
                    .postalCode(order.getShippingAddress().getPostalCode())
                    .country(order.getShippingAddress().getCountry())
                    .build());
        }
        
        // Billing address (optional)
        if (order.hasBillingAddress()) {
            view.setBillingAddress(OrderView.Address.builder()
                    .streetLine1(order.getBillingAddress().getStreetLine1())
                    .streetLine2(order.getBillingAddress().hasStreetLine2() ? order.getBillingAddress().getStreetLine2() : null)
                    .city(order.getBillingAddress().getCity())
                    .state(order.getBillingAddress().getState())
                    .postalCode(order.getBillingAddress().getPostalCode())
                    .country(order.getBillingAddress().getCountry())
                    .build());
        }
        
        view.setAppliedCoupons(order.getAppliedCouponsList());
        view.setCreatedAt(order.getCreatedAt());
        view.setUpdatedAt(order.getUpdatedAt());
        return view;
    }

    /**
     * Maps a list of Order gRPC messages to a list of OrderView DTOs
     * @param orders The list of gRPC Order messages
     * @return List of OrderView DTO objects
     */
    public List<OrderView> toOrderViewList(List<Order> orders) {
        return orders.stream()
                .map(this::toOrderView)
                .collect(Collectors.toList());
    }

    /**
     * Builds CreateOrderRequest from OrderView DTO and idempotency key
     * @param orderView The OrderView DTO
     * @param idempotencyKey The idempotency key (optional)
     * @return CreateOrderRequest object
     */
    public CreateOrderRequest toCreateOrderRequest(OrderView orderView, String idempotencyKey) {
        CreateOrderRequest.Builder builder = CreateOrderRequest.newBuilder()
                .setUserId(orderView.getUserId())
                .setShippingAddress(toAddress(orderView.getShippingAddress()));
        
        if (orderView.getBillingAddress() != null) {
            builder.setBillingAddress(toAddress(orderView.getBillingAddress()));
        }
        if (orderView.getPaymentMethod() != null) {
            builder.setPaymentMethod(PaymentMethod.valueOf(orderView.getPaymentMethod()));
        }
        if (orderView.getCurrency() != null) {
            builder.setCurrency(orderView.getCurrency());
        }
        if (idempotencyKey != null) {
            builder.setIdempotencyKey(idempotencyKey);
        }
        
        // Add coupons if provided
        if (orderView.getAppliedCoupons() != null && !orderView.getAppliedCoupons().isEmpty()) {
            builder.addAllCoupons(orderView.getAppliedCoupons());
        }

        // Add order items
        for (OrderView.Item item : orderView.getItems()) {
            RequestOrderItem.Builder itemBuilder = RequestOrderItem.newBuilder()
                    .setProductId(item.getProductId())
                    .setQuantity(item.getQuantity());
            if (item.getMetadata() != null) {
                itemBuilder.putAllMetadata(item.getMetadata());
            }
            builder.addItems(itemBuilder);
        }
        
        return builder.build();
    }

    /**
     * Builds GetOrderByIdRequest from order ID
     * @param orderId The order ID
     * @return GetOrderByIdRequest object
     */
    public GetOrderByIdRequest toGetOrderByIdRequest(String orderId) {
        return GetOrderByIdRequest.newBuilder()
                .setOrderId(orderId)
                .build();
    }

    /**
     * Builds ListOrdersRequest from pagination and filters
     * @param pagination The pagination parameters
     * @param userId The user ID filter (optional)
     * @param status The status filter (optional)
     * @param createdFrom The created from date filter (optional)
     * @param createdTo The created to date filter (optional)
     * @return ListOrdersRequest object
     */
    public ListOrdersRequest toListOrdersRequest(Pagination pagination, String userId, String status, String createdFrom, String createdTo) {
        ListOrdersRequest.Builder builder = ListOrdersRequest.newBuilder()
                .setPage(pagination.getPage())
                .setPageSize(pagination.getPageSize());
        
        if (userId != null) {
            builder.setUserId(userId);
        }
        if (status != null) {
            builder.setStatusFilter(OrderStatus.valueOf(status));
        }
        if (createdFrom != null) {
            builder.setCreatedFrom(createdFrom);
        }
        if (createdTo != null) {
            builder.setCreatedTo(createdTo);
        }
        
        return builder.build();
    }

    /**
     * Builds UpdateOrderStatusRequest from order ID and status update request
     * @param orderId The order ID
     * @param request The status update request
     * @return UpdateOrderStatusRequest object
     */
    public UpdateOrderStatusRequest toUpdateOrderStatusRequest(String orderId, UpdateOrderStatusHttpRequest request) {
        UpdateOrderStatusRequest.Builder builder = UpdateOrderStatusRequest.newBuilder()
                .setOrderId(orderId)
                .setStatus(OrderStatus.valueOf(request.getStatus()));
        
        if (request.getExpectedVersion() != null) {
            builder.setExpectedVersion(request.getExpectedVersion());
        }
        if (request.getReason() != null) {
            builder.setReason(request.getReason());
        }
        
        return builder.build();
    }

    /**
     * Builds CancelOrderRequest from order ID and cancellation parameters
     * @param orderId The order ID
     * @param reason The cancellation reason (optional)
     * @param expectedVersion The expected version (optional)
     * @return CancelOrderRequest object
     */
    public CancelOrderRequest toCancelOrderRequest(String orderId, String reason, Long expectedVersion) {
        CancelOrderRequest.Builder builder = CancelOrderRequest.newBuilder()
                .setOrderId(orderId);
        
        if (reason != null) {
            builder.setReason(reason);
        }
        if (expectedVersion != null) {
            builder.setExpectedVersion(expectedVersion);
        }
        
        return builder.build();
    }

    /**
     * Converts OrderView.Address to gRPC Address
     * @param address The OrderView.Address
     * @return gRPC Address object
     */
    private Address toAddress(OrderView.Address address) {
        Address.Builder builder = Address.newBuilder()
                .setStreetLine1(address.getStreetLine1())
                .setCity(address.getCity())
                .setState(address.getState())
                .setPostalCode(address.getPostalCode())
                .setCountry(address.getCountry());
        
        if (address.getStreetLine2() != null) {
            builder.setStreetLine2(address.getStreetLine2());
        }
        
        return builder.build();
    }

    /**
     * Maps order items from request to OrderView.Item
     */
    private List<OrderView.Item> mapOrderItems(CreateOrderHttpRequest request) {
        return request.getItems().stream()
                .map(this::mapOrderItem)
                .collect(Collectors.toList());
    }

    /**
     * Maps a single order item
     */
    private OrderView.Item mapOrderItem(CreateOrderHttpRequest.Item item) {
        return OrderView.Item.builder()
                .productId(item.getProductId())
                .quantity(item.getQuantity())
                .metadata(item.getMetadata())
                .build();
    }

    /**
     * Builds shipping address from request
     */
    private OrderView.Address buildShippingAddress(CreateOrderHttpRequest request) {
        return OrderView.Address.builder()
                .streetLine1(request.getShippingStreetLine1())
                .streetLine2(request.getShippingStreetLine2())
                .city(request.getShippingCity())
                .state(request.getShippingState())
                .postalCode(request.getShippingPostalCode())
                .country(request.getShippingCountry())
                .build();
    }

    /**
     * Builds billing address from request, falls back to shipping address if billing not provided
     */
    private OrderView.Address buildBillingAddress(CreateOrderHttpRequest request, OrderView.Address shippingAddress) {
        if (request.getBillingStreetLine1() != null && request.getBillingCity() != null) {
            return OrderView.Address.builder()
                    .streetLine1(request.getBillingStreetLine1())
                    .streetLine2(request.getBillingStreetLine2())
                    .city(request.getBillingCity())
                    .state(request.getBillingState())
                    .postalCode(request.getBillingPostalCode())
                    .country(request.getBillingCountry())
                    .build();
        } else {
            // Use shipping address as billing address if not provided
            return shippingAddress;
        }
    }
}
