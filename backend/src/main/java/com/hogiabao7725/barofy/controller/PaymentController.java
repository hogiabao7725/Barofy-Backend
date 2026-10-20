package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.payment.response.PaymentIntentResponse;
import com.hogiabao7725.barofy.dto.payment.response.PaymentStatusResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/{orderId}/intent")
    public ApiResponse<PaymentIntentResponse> createPaymentIntent(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId
    ) {
        PaymentIntentResponse response = paymentService.createPaymentIntent(principal.id(), orderId);
        return ApiResponse.success("Payment intent created successfully", response);
    }

    @GetMapping("/{orderId}/status")
    public ApiResponse<PaymentStatusResponse> getPaymentStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId
    ) {
        PaymentStatusResponse response = paymentService.getPaymentStatus(principal.id(), orderId);
        return ApiResponse.success("Payment status retrieved successfully", response);
    }
}
