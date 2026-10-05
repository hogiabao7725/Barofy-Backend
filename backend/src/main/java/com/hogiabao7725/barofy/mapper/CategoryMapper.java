package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.category.request.AdminCategoryRequest;
import com.hogiabao7725.barofy.dto.category.response.AdminCategoryDetailResponse;
import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "imageUrl", source = "imageUrl")
    CategorySummaryResponse toSummaryResponse(Category category, String imageUrl);

    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "isActive", source = "category.active")
    AdminCategoryDetailResponse toAdminDetailResponse(Category category, String imageUrl);

    @Mapping(target = "id", ignore = true)
    Category toEntity(AdminCategoryRequest request);
}
