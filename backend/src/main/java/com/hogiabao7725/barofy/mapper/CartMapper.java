package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.cart.response.CartProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(target = "imageUrl", source = "imageUrl")
    CartProductResponse toProductResponse(Product product, String imageUrl);
}

