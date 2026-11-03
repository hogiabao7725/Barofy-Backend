package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.wishlist.response.WishlistCategoryResponse;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistProductResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WishlistMapper {

    WishlistCategoryResponse toCategoryResponse(Category category);

    @Mapping(target = "id", source = "product.id")
    WishlistProductResponse toProductResponse(Product product, String imageUrl, boolean isAvailable);
}
