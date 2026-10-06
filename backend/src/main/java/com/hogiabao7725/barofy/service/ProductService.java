package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;

import java.util.List;

public interface ProductService {

    AdminProductDetailResponse createProduct(AdminProductRequest request);

    List<AdminProductSummaryResponse> getAllProductsForAdmin();
}
