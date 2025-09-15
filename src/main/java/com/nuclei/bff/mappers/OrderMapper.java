package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.CreateOrderRequestDto;
import com.nuclei.bff.dto.MoneyDto;
import com.nuclei.bff.dto.OrderDto;
import com.nuclei.bff.dto.Pagination;
import com.nuclei.bff.dto.UpdateOrderStatusRequestDto;
import com.nuclei.order.v1.messages.Address;
import com.nuclei.order.v1.messages.CancelOrderRequest;
import com.nuclei.order.v1.messages.CreateOrderRequest;
import com.nuclei.order.v1.messages.GetOrderByIdRequest;
import com.nuclei.order.v1.messages.ListOrdersRequest;
import com.nuclei.order.v1.messages.Order;
import com.nuclei.order.v1.messages.OrderItem;
import com.nuclei.order.v1.messages.OrderStatus;
import com.nuclei.order.v1.messages.PaymentMethod;
import com.nuclei.order.v1.messages.RequestOrderItem;
import com.nuclei.order.v1.messages.UpdateOrderStatusRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    /**
     * Maps CreateOrderRequestDto to OrderDto
     * @param request The HTTP request containing order creation data
     * @param userId The user ID for the order
     * @return OrderDto object ready for order creation
     */
    public OrderDto toOrderView(final CreateOrderRequestDto request,
                                final String userId) {
        final OrderDto.Address shippingAddress = buildShippingAddress(request);
        final OrderDto.Address billingAddress = buildBillingAddress(request, shippingAddress);
        
        return OrderDto.builder()
                .userId(userId)
                .items(mapOrderItems(request))
                .paymentMethod(request.getPaymentMethod())
                .shippingAddress(shippingAddress)
                .billingAddress(billingAddress)
                .idempotencyKey(request.getIdempotencyKey())
                .appliedCoupons(request.getCoupons())
                .build();
    }

    /**
     * Maps Order gRPC message to OrderDto DTO
     * @param order The gRPC Order message
     * @return OrderDto DTO object
     */
    public OrderDto toOrderView(final Order order) {
        final OrderDto view = new OrderDto();
        view.setId(order.getOrderId()); // Business order ID (S-AAAAA-ZZZ-WW format)
        view.setUserId(order.getUserId());
        
        final List<OrderDto.Item> items = new ArrayList<>();
        for (final OrderItem orderItem : order.getItemsList()) {
            final OrderDto.Item item = new OrderDto.Item();
            item.setProductId(orderItem.getProductId());
            item.setQuantity(orderItem.getQuantity());
            item.setUnitPrice(MoneyDto.builder()
                    .amount(orderItem.getUnitPrice().getAmount())
                    .currency(orderItem.getUnitPrice().getCurrency())
                    .build());
            item.setTotalPrice(MoneyDto.builder()
                    .amount(orderItem.getTotalPrice().getAmount())
                    .currency(orderItem.getTotalPrice().getCurrency())
                    .build());
            item.setMetadata(orderItem.getMetadataMap());
            items.add(item);
        }
        view.setItems(items);
        
        // Set MoneyDto fields
        view.setSubtotal(MoneyDto.builder()
                .amount(order.getSubtotal().getAmount())
                .currency(order.getSubtotal().getCurrency())
                .build());
        view.setTax(MoneyDto.builder()
                .amount(order.getTax().getAmount())
                .currency(order.getTax().getCurrency())
                .build());
        view.setShipping(MoneyDto.builder()
                .amount(order.getShipping().getAmount())
                .currency(order.getShipping().getCurrency())
                .build());
        view.setDiscounts(MoneyDto.builder()
                .amount(order.getDiscounts().getAmount())
                .currency(order.getDiscounts().getCurrency())
                .build());
        view.setTotal(MoneyDto.builder()
                .amount(order.getTotal().getAmount())
                .currency(order.getTotal().getCurrency())
                .build());
        
        view.setStatus(order.getStatus().name());
        view.setPaymentStatus(order.getPaymentStatus().name());
        view.setPaymentMethod(order.getPaymentMethod().name());
        
        // Shipping address
        if (order.hasShippingAddress()) {
            view.setShippingAddress(OrderDto.Address.builder()
                    .streetLine1(order.getShippingAddress().getStreetLine1())
                    .streetLine2(order.getShippingAddress().hasStreetLine2() ? order.getShippingAddress().getStreetLine2() : "")
                    .city(order.getShippingAddress().getCity())
                    .state(order.getShippingAddress().getState())
                    .postalCode(order.getShippingAddress().getPostalCode())
                    .country(order.getShippingAddress().getCountry())
                    .build());
        }
        
        // Billing address (optional)
        if (order.hasBillingAddress()) {
            view.setBillingAddress(OrderDto.Address.builder()
                    .streetLine1(order.getBillingAddress().getStreetLine1())
                    .streetLine2(order.getBillingAddress().hasStreetLine2() ? order.getBillingAddress().getStreetLine2() : "")
                    .city(order.getBillingAddress().getCity())
                    .state(order.getBillingAddress().getState())
                    .postalCode(order.getBillingAddress().getPostalCode())
                    .country(order.getBillingAddress().getCountry())
                    .build());
        }
        
        view.setAppliedCoupons(order.getAppliedCouponsList());
        if (order.hasReservationId()) {
            view.setReservationId(order.getReservationId());
        }
        view.setVersion(String.valueOf(order.getVersion()));
        view.setCreatedAt(order.getCreatedAt());
        view.setUpdatedAt(order.getUpdatedAt());
        return view;
    }

    /**
     * Maps a list of Order gRPC messages to a list of OrderDto DTOs
     * @param orders The list of gRPC Order messages
     * @return List of OrderDto DTO objects
     */
    public List<OrderDto> toOrderViewList(final List<Order> orders) {
        return orders.stream()
                .map(this::toOrderView)
                .collect(Collectors.toList());
    }

    /**
     * Builds CreateOrderRequest from OrderDto DTO and idempotency key
     * @param order The OrderDto DTO
     * @param idempotencyKey The idempotency key (optional)
     * @return CreateOrderRequest object
     */
    public CreateOrderRequest toCreateOrderRequest(final OrderDto order,
                                                   final String idempotencyKey) {
        final CreateOrderRequest.Builder builder = CreateOrderRequest.newBuilder()
                .setUserId(order.getUserId())
                .setShippingAddress(toAddress(order.getShippingAddress()));
        
        if (order.getBillingAddress() != null) {
            builder.setBillingAddress(toAddress(order.getBillingAddress()));
        }
        if (order.getPaymentMethod() != null) {
            builder.setPaymentMethod(PaymentMethod.valueOf(order.getPaymentMethod()));
        }
        // Currency is now handled within MoneyDto objects, so we don't need to set it separately
        if (idempotencyKey != null) {
            builder.setIdempotencyKey(idempotencyKey);
        }
        
        // Add coupons if provided
        if (order.getAppliedCoupons() != null && !order.getAppliedCoupons().isEmpty()) {
            builder.addAllCoupons(order.getAppliedCoupons());
        }

        // Add order items
        for (final OrderDto.Item item : order.getItems()) {
            final RequestOrderItem.Builder itemBuilder = RequestOrderItem.newBuilder()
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
    public GetOrderByIdRequest toGetOrderByIdRequest(final String orderId) {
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
    public ListOrdersRequest toListOrdersRequest(final Pagination pagination,
                                                 final String userId,
                                                 final String status,
                                                 final String createdFrom,
                                                 final String createdTo) {
        final ListOrdersRequest.Builder builder = ListOrdersRequest.newBuilder()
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
    public UpdateOrderStatusRequest toUpdateOrderStatusRequest(final String orderId,
                                                               final UpdateOrderStatusRequestDto request) {
        final UpdateOrderStatusRequest.Builder builder = UpdateOrderStatusRequest.newBuilder()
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
    public CancelOrderRequest toCancelOrderRequest(final String orderId,
                                                   final String reason,
                                                   final Long expectedVersion) {
        final CancelOrderRequest.Builder builder = CancelOrderRequest.newBuilder()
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
     * Converts OrderDto.Address to gRPC Address
     * @param address The OrderDto.Address
     * @return gRPC Address object
     */
    private Address toAddress(final OrderDto.Address address) {
        final Address.Builder builder = Address.newBuilder()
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
     * Maps order items from request to OrderDto.Item
     */
    private List<OrderDto.Item> mapOrderItems(final CreateOrderRequestDto request) {
        return request.getItems().stream()
                .map(this::mapOrderItem)
                .collect(Collectors.toList());
    }

    /**
     * Maps a single order item
     */
    private OrderDto.Item mapOrderItem(final CreateOrderRequestDto.Item item) {
        return OrderDto.Item.builder()
                .productId(item.getProductId())
                .quantity(item.getQuantity())
                .metadata(item.getMetadata())
                .build();
    }

    /**
     * Builds shipping address from request
     */
    private OrderDto.Address buildShippingAddress(final CreateOrderRequestDto request) {
        return OrderDto.Address.builder()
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
    private OrderDto.Address buildBillingAddress(final CreateOrderRequestDto request, final OrderDto.Address shippingAddress) {
        if (request.getBillingStreetLine1() != null && request.getBillingCity() != null) {
            return OrderDto.Address.builder()
                    .streetLine1(request.getBillingStreetLine1())
                    .streetLine2(request.getBillingStreetLine2())
                    .city(request.getBillingCity())
                    .state(request.getBillingState())
                    .postalCode(request.getBillingPostalCode())
                    .country(request.getBillingCountry())
                    .build();
        }
        // Use shipping address as billing address if not provided
        return shippingAddress;
    }
}
