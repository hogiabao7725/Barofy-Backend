package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderSummaryResponse;
import com.hogiabao7725.barofy.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public ApiResponse<List<AdminOrderSummaryResponse>> getAllOrders() {
        List<AdminOrderSummaryResponse> response = orderService.getAllOrdersForAdmin();
        return ApiResponse.success("Admin orders fetched successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminOrderDetailResponse> getOrderDetail(@PathVariable String id) {
        AdminOrderDetailResponse response = orderService.getOrderDetailForAdmin(id);
        return ApiResponse.success("Admin order detail fetched successfully", response);
    }
}
