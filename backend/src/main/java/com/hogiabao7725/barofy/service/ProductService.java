package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    AdminProductDetailResponse createProduct(AdminProductRequest request);

    List<AdminProductSummaryResponse> getAllProductsForAdmin();

    AdminProductDetailResponse getProductByIdForAdmin(UUID id);

    AdminProductDetailResponse updateProduct(UUID id, AdminProductRequest request);

    AdminProductDetailResponse updateProductStatus(UUID id, boolean isActive);

    List<ProductSummaryResponse> getActiveProducts();

    ProductDetailResponse getActiveProductById(UUID id);
}

