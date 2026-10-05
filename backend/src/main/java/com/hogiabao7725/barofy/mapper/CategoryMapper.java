package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "imageUrl", source = "imageUrl")
    CategorySummaryResponse toSummaryResponse(Category category, String imageUrl);
}
