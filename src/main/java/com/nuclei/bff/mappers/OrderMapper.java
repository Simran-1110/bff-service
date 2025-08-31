package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.CreateOrderHttpRequest;
import com.nuclei.bff.dto.OrderView;
import org.springframework.stereotype.Component;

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
     * Maps order items from request to OrderView.Item
     */
    private java.util.List<OrderView.Item> mapOrderItems(CreateOrderHttpRequest request) {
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
