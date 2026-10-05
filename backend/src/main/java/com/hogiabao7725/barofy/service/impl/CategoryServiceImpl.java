package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.mapper.CategoryMapper;
import com.hogiabao7725.barofy.repository.CategoryRepository;
import com.hogiabao7725.barofy.service.CategoryService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ObjectStorageService objectStorageService;

    @Override
    @Transactional(readOnly = true)
    public List<CategorySummaryResponse> getActiveCategories() {
        return categoryRepository.findAllByIsActiveTrueOrderByNameAsc()
                .stream()
                .map(category -> categoryMapper.toSummaryResponse(
                        category,
                        objectStorageService.getPublicUrl(category.getImageKey())
                ))
                .toList();
    }
}
