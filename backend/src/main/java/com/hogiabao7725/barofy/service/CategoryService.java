package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;

import java.util.List;

public interface CategoryService {

    List<CategorySummaryResponse> getActiveCategories();
}
