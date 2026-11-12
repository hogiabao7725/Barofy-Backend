package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.common.PageResponse;
import com.hogiabao7725.barofy.dto.common.PaginationRequest;
import com.hogiabao7725.barofy.dto.product.request.ProductFilterRequest;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryResponse>> getActiveProducts(
            @ModelAttribute ProductFilterRequest filterRequest,
            @ModelAttribute PaginationRequest paginationRequest
            ) {
        PageResponse<ProductSummaryResponse> response
                = productService.getActiveProducts(filterRequest, paginationRequest);
        return ApiResponse.success("Products fetched successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDetailResponse> getActiveProductById(@PathVariable UUID id) {
        ProductDetailResponse response = productService.getActiveProductById(id);
        return ApiResponse.success("Product detail fetched successfully", response);
    }
}
