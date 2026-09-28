package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.request.ProductCreateRequest;
import com.hogiabao7725.barofy.dto.response.ProductResponse;

public interface ProductService {

    ProductResponse create(ProductCreateRequest request);
}
