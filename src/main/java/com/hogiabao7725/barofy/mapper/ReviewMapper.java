package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.review.response.ReviewItemResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewProductResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewerResponse;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.Review;
import com.hogiabao7725.barofy.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    ReviewProductResponse toProductResponse(Product product, String imageUrl);

    @Mapping(target = "id", source = "review.id")
    @Mapping(target = "orderId", source = "review.order.id")
    @Mapping(target = "product", source = "productResponse")
    ReviewResponse toResponse(Review review, ReviewProductResponse productResponse);

    @Mapping(target = "fullName", source = "user.name")
    ReviewerResponse toReviewerResponse(User user, String avatarUrl);

    @Mapping(target = "id", source = "review.id")
    @Mapping(target = "reviewer", source = "reviewerResponse")
    ReviewItemResponse toItemResponse(Review review, ReviewerResponse reviewerResponse);
}
