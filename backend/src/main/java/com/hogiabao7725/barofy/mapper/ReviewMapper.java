package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.review.response.ReviewProductResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "imageUrl", source = "imageUrl")
    ReviewProductResponse toProductResponse(Product product, String imageUrl);

    @Mapping(target = "id", source = "review.id")
    @Mapping(target = "orderId", source = "review.order.id")
    @Mapping(target = "product", source = "productResponse")
    ReviewResponse toResponse(Review review, ReviewProductResponse productResponse);
}
