package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.category.request.AdminCategoryRequest;
import com.hogiabao7725.barofy.dto.category.response.AdminCategoryDetailResponse;
import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.CategoryMapper;
import com.hogiabao7725.barofy.repository.CategoryRepository;
import com.hogiabao7725.barofy.service.CategoryService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ObjectStorageService objectStorageService;

    @Override
    @Transactional(readOnly = true)
    public List<CategorySummaryResponse> getActiveCategories() {
        return categoryRepository.findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(category -> categoryMapper.toSummaryResponse(
                        category,
                        objectStorageService.getPublicUrl(category.getImageKey())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategorySummaryResponse getActiveCategoryById(UUID id) {
        Category category = categoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        String imageUrl = objectStorageService.getPublicUrl(category.getImageKey());
        return categoryMapper.toSummaryResponse(category, imageUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminCategoryDetailResponse> getAllCategoriesForAdmin() {
        return categoryRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(category -> categoryMapper.toAdminDetailResponse(
                        category,
                        objectStorageService.getPublicUrl(category.getImageKey())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminCategoryDetailResponse getCategoryByIdForAdmin(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        String imageUrl = objectStorageService.getPublicUrl(category.getImageKey());
        return categoryMapper.toAdminDetailResponse(category, imageUrl);
    }

    @Override
    @Transactional
    public AdminCategoryDetailResponse createCategory(AdminCategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new AppException(ErrorCode.CATEGORY_NAME_ALREADY_EXISTS);
        }
        Category category = categoryMapper.toEntity(request);
        Category savedCategory = categoryRepository.save(category);
        String imageUrl = objectStorageService.getPublicUrl(savedCategory.getImageKey());
        return categoryMapper.toAdminDetailResponse(savedCategory, imageUrl);
    }

    @Override
    @Transactional
    public AdminCategoryDetailResponse updateCategory(UUID id, AdminCategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        boolean isNameChanged = !category.getName().equalsIgnoreCase(request.name());
        if (isNameChanged && categoryRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new AppException(ErrorCode.CATEGORY_NAME_ALREADY_EXISTS);
        }

        categoryMapper.updateEntityFromRequest(request, category);
        Category updatedCategory = categoryRepository.save(category);
        String imageUrl = objectStorageService.getPublicUrl(updatedCategory.getImageKey());
        return categoryMapper.toAdminDetailResponse(updatedCategory, imageUrl);
    }

    @Override
    @Transactional
    public AdminCategoryDetailResponse updateCategoryStatus(UUID id, boolean isActive) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        category.setActive(isActive);

        String imageUrl = objectStorageService.getPublicUrl(category.getImageKey());
        return categoryMapper.toAdminDetailResponse(category, imageUrl);
    }

    // Internal Methods

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> findEntityById(UUID id) {
        return categoryRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Category getEntityById(UUID id) {
        return findEntityById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}
