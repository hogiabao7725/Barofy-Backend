package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.UpdateOrderStatusRequest;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderSummaryResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderDetailResponse createOrder(UUID userId, CreateOrderRequest request);

    List<OrderSummaryResponse> getMyOrders(UUID userId);

    OrderDetailResponse getOrderDetail(UUID userId, String id);

    OrderDetailResponse cancelOrder(UUID userId, String id);

    List<AdminOrderSummaryResponse> getAllOrdersForAdmin();

    AdminOrderDetailResponse getOrderDetailForAdmin(String id);

    AdminOrderDetailResponse updateOrderStatusForAdmin(String id, UpdateOrderStatusRequest request);
}
