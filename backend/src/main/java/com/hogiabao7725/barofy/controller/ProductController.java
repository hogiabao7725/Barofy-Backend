package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.util.IdParser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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
    public ApiResponse<List<ProductSummaryResponse>> getActiveProducts() {
        List<ProductSummaryResponse> response = productService.getActiveProducts();
        return ApiResponse.success("Products fetched successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDetailResponse> getActiveProductById(@PathVariable String id) {
        UUID productId = IdParser.parseUuid(id, ErrorCode.PRODUCT_NOT_FOUND);
        ProductDetailResponse response = productService.getActiveProductById(productId);
        return ApiResponse.success("Product detail fetched successfully", response);
    }
}
