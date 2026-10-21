package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.review.request.CreateReviewRequest;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;

import java.util.UUID;

public interface ReviewService {

    ReviewResponse createReview(UUID userId, CreateReviewRequest request);
}
