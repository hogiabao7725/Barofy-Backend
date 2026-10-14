package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.request.UpdateProductStatusRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.util.IdParser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AdminProductDetailResponse> createProduct(@Valid @RequestBody AdminProductRequest request) {
        AdminProductDetailResponse response = productService.createProduct(request);
        return ApiResponse.success("Product created successfully", response);
    }

    @GetMapping
    public ApiResponse<List<AdminProductSummaryResponse>> getAllProducts() {
        List<AdminProductSummaryResponse> response = productService.getAllProductsForAdmin();
        return ApiResponse.success("Admin products fetched successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminProductDetailResponse> getProductById(@PathVariable String id) {
        UUID productId = IdParser.parseUuid(id, ErrorCode.PRODUCT_NOT_FOUND);
        AdminProductDetailResponse response = productService.getProductByIdForAdmin(productId);
        return ApiResponse.success("Product detail fetched successfully", response);
    }

    @PutMapping("/{id}")
    public ApiResponse<AdminProductDetailResponse> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody AdminProductRequest request
    ) {
        UUID productId = IdParser.parseUuid(id, ErrorCode.PRODUCT_NOT_FOUND);
        AdminProductDetailResponse response = productService.updateProduct(productId, request);
        return ApiResponse.success("Product updated successfully", response);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<AdminProductSummaryResponse> updateProductStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductStatusRequest request
    ) {
        UUID productId = IdParser.parseUuid(id, ErrorCode.PRODUCT_NOT_FOUND);
        AdminProductSummaryResponse response = productService.updateProductStatus(productId, request.isActive());
        return ApiResponse.success("Product status updated successfully", response);
    }
}
