package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.wishlist.response.WishlistProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WishlistMapper {

    @Mapping(target = "id", source = "product.id")
    WishlistProductResponse toProductResponse(Product product, String imageUrl, boolean isAvailable);
}

