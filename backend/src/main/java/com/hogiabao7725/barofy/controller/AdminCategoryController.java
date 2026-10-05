package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.category.response.AdminCategoryDetailResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.CategoryService;
import com.hogiabao7725.barofy.util.IdParser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<List<AdminCategoryDetailResponse>> getAllCategories() {
        List<AdminCategoryDetailResponse> response = categoryService.getAllCategoriesForAdmin();
        return ApiResponse.success("Admin categories fetched successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminCategoryDetailResponse> getCategoryById(@PathVariable String id) {
        UUID categoryId = IdParser.parseUuid(id, ErrorCode.CATEGORY_NOT_FOUND);
        AdminCategoryDetailResponse response = categoryService.getCategoryByIdForAdmin(categoryId);
        return ApiResponse.success("Category detail fetched successfully", response);
    }
}
