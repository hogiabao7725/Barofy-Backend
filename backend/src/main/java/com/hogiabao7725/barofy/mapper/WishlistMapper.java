package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.WishlistItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WishlistMapper {

    @Mapping(target = "id", source = "product.id")
    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "isAvailable", source = "isAvailable")
    WishlistProductResponse toProductResponse(Product product, String imageUrl, boolean isAvailable);

    @Mapping(target = "id", source = "item.id")
    @Mapping(target = "addedAt", source = "item.createdAt")
    @Mapping(target = "product", source = "productResponse")
    WishlistItemResponse toItemResponse(WishlistItem item, WishlistProductResponse productResponse);
}
