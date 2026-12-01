package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.common.PageResponse;
import com.hogiabao7725.barofy.dto.common.PaginationRequest;
import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.request.ProductFilterRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;
import com.hogiabao7725.barofy.entity.Product;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductService {

    // APIs
    AdminProductDetailResponse createProduct(AdminProductRequest request);

    List<AdminProductSummaryResponse> getAllProductsForAdmin();

    AdminProductDetailResponse getProductByIdForAdmin(UUID id);

    AdminProductDetailResponse updateProduct(UUID id, AdminProductRequest request);

    AdminProductSummaryResponse updateProductStatus(UUID id, boolean isActive);

    PageResponse<ProductSummaryResponse> getActiveProducts(ProductFilterRequest request, PaginationRequest pagination);

    ProductDetailResponse getActiveProductById(UUID id);

    // Internal
    Product getActiveEntityById(UUID id);

    Product getEntityById(UUID id);

    void deductStock(UUID productId, int quantity);

    void restoreStock(UUID productId, int quantity);

    void updateRatingSummary(UUID productId, Integer totalReviews, BigDecimal averageRating);

    // RAG
    Optional<Product> getEntityWithCategoryById(UUID id);

    List<Product> getEntitiesWithCategoryByIds(Collection<UUID> ids);

    List<Product> getAllEntitiesForIndexing();
}

