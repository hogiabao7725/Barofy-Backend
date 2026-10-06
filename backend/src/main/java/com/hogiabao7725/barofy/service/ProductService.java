package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;

public interface ProductService {

    AdminProductDetailResponse createProduct(AdminProductRequest request);
}
