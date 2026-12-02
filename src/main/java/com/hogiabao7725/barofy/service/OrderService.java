package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderStatusCountResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.entity.Order;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderService {

    // APIs
    OrderDetailResponse createOrder(UUID userId, CreateOrderRequest request);

    List<OrderSummaryResponse> getMyOrders(UUID userId, OrderFilterRequest request);

    OrderStatusCountResponse getMyOrderStatusCounts(UUID userId);

    OrderDetailResponse getOrderDetail(UUID userId, UUID orderId);

    OrderDetailResponse cancelOrder(UUID userId, UUID orderId);

    // Internals
    Order getEntityByIdAndUserId(UUID orderId, UUID userId);

    boolean hasProduct(UUID orderId, UUID productId);

    Order save(Order order);

    List<UUID> getExpiredPendingOrderIds(Instant cutoffTime);

    void cancelExpiredOrder(UUID orderId);

    // Internals - For AI
    Optional<OrderDetailResponse> getOrderDetailByOrderNumber(UUID userId, String orderNumber);

    List<Order> getEntitiesByOrderNumberInAndUserId(Collection<String> orderNumbers, UUID userId);
}

