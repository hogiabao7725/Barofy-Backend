package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<List<CategorySummaryResponse>> getActiveCategories() {
        List<CategorySummaryResponse> response = categoryService.getActiveCategories();
        return ApiResponse.success("Categories fetched successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<CategorySummaryResponse> getActiveCategoryById(@PathVariable UUID id) {
        CategorySummaryResponse response = categoryService.getActiveCategoryById(id);
        return ApiResponse.success("Category fetched successfully", response);
    }
}
