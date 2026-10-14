package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ApiResponse<OrderDetailResponse> createOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        OrderDetailResponse response = orderService.createOrder(principal.id(), request);
        return ApiResponse.success("Order created successfully", response);
    }
}
