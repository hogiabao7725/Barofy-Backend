package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.category.request.AdminCategoryRequest;
import com.hogiabao7725.barofy.dto.category.response.AdminCategoryDetailResponse;
import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryService {

    // APIs
    List<CategorySummaryResponse> getActiveCategories();

    CategorySummaryResponse getActiveCategoryById(UUID id);

    List<AdminCategoryDetailResponse> getAllCategoriesForAdmin();

    AdminCategoryDetailResponse getCategoryByIdForAdmin(UUID id);

    AdminCategoryDetailResponse createCategory(AdminCategoryRequest request);

    AdminCategoryDetailResponse updateCategory(UUID id, AdminCategoryRequest request);

    AdminCategoryDetailResponse updateCategoryStatus(UUID id, boolean isActive);

    // Internal
    Optional<Category> findEntityById(UUID id);

    Category getEntityById(UUID id);
}
