package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderStatusCountResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderDetailResponse> createOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        OrderDetailResponse response = orderService.createOrder(principal.id(), request);
        return ApiResponse.success("Order created successfully", response);
    }

    @GetMapping
    public ApiResponse<List<OrderSummaryResponse>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @ModelAttribute OrderFilterRequest filterRequest
    ) {
        List<OrderSummaryResponse> response = orderService.getMyOrders(principal.id(), filterRequest);
        return ApiResponse.success("Orders retrieved successfully", response);
    }

    @GetMapping("/status-counts")
    public ApiResponse<OrderStatusCountResponse> getMyOrderStatusCounts(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        OrderStatusCountResponse response = orderService.getMyOrderStatusCounts(principal.id());
        return ApiResponse.success("Order status counts retrieved successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        OrderDetailResponse response = orderService.getOrderDetail(principal.id(), id);
        return ApiResponse.success("Order retrieved successfully", response);
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<OrderDetailResponse> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        OrderDetailResponse response = orderService.cancelOrder(principal.id(), id);
        return ApiResponse.success("Order cancelled successfully", response);
    }
}
