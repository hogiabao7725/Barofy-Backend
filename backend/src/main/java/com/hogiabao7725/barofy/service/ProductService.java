package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.request.ProductCreateRequest;
import com.hogiabao7725.barofy.dto.request.ProductUpdateRequest;
import com.hogiabao7725.barofy.dto.response.ProductResponse;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    // APIs
    ProductResponse create(ProductCreateRequest request);

    ProductResponse getById(UUID id);

    List<ProductResponse> getAll();

    ProductResponse update(UUID id, ProductUpdateRequest request);

    void delete(UUID id);
}
