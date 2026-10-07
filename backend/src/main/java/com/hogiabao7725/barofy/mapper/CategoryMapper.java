package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.category.request.AdminCategoryRequest;
import com.hogiabao7725.barofy.dto.category.response.AdminCategoryDetailResponse;
import com.hogiabao7725.barofy.dto.category.response.CategoryBriefResponse;
import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryBriefResponse toBriefResponse(Category category);

    @Mapping(target = "imageUrl", source = "imageUrl")
    CategorySummaryResponse toSummaryResponse(Category category, String imageUrl);

    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "isActive", source = "category.active")
    AdminCategoryDetailResponse toAdminDetailResponse(Category category, String imageUrl);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", source = "isActive")
    Category toEntity(AdminCategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", source = "isActive")
    void updateEntityFromRequest(AdminCategoryRequest request, @MappingTarget Category category);
}
