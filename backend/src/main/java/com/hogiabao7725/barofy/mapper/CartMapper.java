package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.cart.response.CartItemResponse;
import com.hogiabao7725.barofy.dto.cart.response.CartProductResponse;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(target = "id", source = "product.id")
    @Mapping(target = "imageUrl", source = "imageUrl")
    CartProductResponse toProductResponse(Product product, String imageUrl);

    @Mapping(target = "id", source = "item.id")
    @Mapping(target = "quantity", source = "item.quantity")
    @Mapping(target = "product", source = "productResponse")
    CartItemResponse toItemResponse(
            CartItem item,
            CartProductResponse productResponse,
            BigDecimal subtotal,
            boolean isAvailable
    );

    @Mapping(target = "id", source = "cartId")
    CartResponse toCartResponse(
            UUID cartId,
            Integer totalQuantity,
            BigDecimal totalPrice,
            List<CartItemResponse> items
    );
}
