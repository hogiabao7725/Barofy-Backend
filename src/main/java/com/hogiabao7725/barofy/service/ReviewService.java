package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.review.request.CreateReviewRequest;
import com.hogiabao7725.barofy.dto.review.request.UpdateReviewRequest;
import com.hogiabao7725.barofy.dto.review.response.ReviewItemResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;

import java.util.List;
import java.util.UUID;

public interface ReviewService {

    ReviewResponse createReview(UUID userId, CreateReviewRequest request);

    List<ReviewResponse> getReviewsByOrderId(UUID userId, UUID orderId);

    ReviewResponse updateReview(UUID userId, UUID reviewId, UpdateReviewRequest request);

    void deleteReview(UUID userId, UUID reviewId);

    List<ReviewItemResponse> getProductReviews(UUID productId);
}
