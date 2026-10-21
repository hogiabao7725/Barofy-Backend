package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.review.request.CreateReviewRequest;
import com.hogiabao7725.barofy.dto.review.request.UpdateReviewRequest;
import com.hogiabao7725.barofy.dto.review.response.ReviewItemResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ReviewResponse> createReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        ReviewResponse response = reviewService.createReview(principal.id(), request);
        return ApiResponse.success("Review submitted successfully", response);
    }

    @GetMapping("/orders/{orderId}")
    public ApiResponse<List<ReviewResponse>> getReviewsByOrderId(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId
    ) {
        List<ReviewResponse> response = reviewService.getReviewsByOrderId(principal.id(), orderId);
        return ApiResponse.success("Reviews retrieved successfully", response);
    }

    @PutMapping("/{id}")
    public ApiResponse<ReviewResponse> updateReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateReviewRequest request
    ) {
        ReviewResponse response = reviewService.updateReview(principal.id(), id, request);
        return ApiResponse.success("Review updated successfully", response);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        reviewService.deleteReview(principal.id(), id);
        return ApiResponse.success("Review deleted successfully");
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<List<ReviewItemResponse>> getProductReviews(@PathVariable UUID productId) {
        List<ReviewItemResponse> response = reviewService.getProductReviews(productId);
        return ApiResponse.success("Product reviews retrieved successfully", response);
    }
}
