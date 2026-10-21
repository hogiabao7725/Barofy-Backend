package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.review.model.RatingSummary;
import com.hogiabao7725.barofy.dto.review.request.CreateReviewRequest;
import com.hogiabao7725.barofy.dto.review.response.ReviewProductResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.Review;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.ReviewMapper;
import com.hogiabao7725.barofy.repository.ReviewRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.OrderService;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductService productService;
    private final OrderService orderService;
    private final ReviewMapper reviewMapper;
    private final ObjectStorageService objectStorageService;

    @Override
    public ReviewResponse createReview(UUID userId, CreateReviewRequest request) {
        UUID orderId = request.orderId();
        UUID productId = request.productId();

        // Validate business rules
        Order order = orderService.getEntityByIdAndUserId(orderId, userId);
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new AppException(ErrorCode.ORDER_NOT_DELIVERED);
        }

        if (!orderService.hasProduct(orderId, productId)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_IN_ORDER);
        }

        if (reviewRepository.existsByUserIdAndOrderIdAndProductId(userId, orderId, productId)) {
            throw new AppException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        // Fetch entities
        Product product = productService.getEntityById(productId);
        User user = order.getUser();

        // Save review
        Review review = Review.builder()
                .user(user)
                .order(order)
                .product(product)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update rating summary on Product
        RatingSummary summary = reviewRepository.calculateRatingSummary(product.getId());

        int totalReviews = Optional.ofNullable(summary)
                .map(RatingSummary::getTotalReviews)
                .map(Long::intValue)
                .orElse(0);

        BigDecimal averageRating = Optional.ofNullable(summary)
                .map(RatingSummary::getAverageRating)
                .map(avg -> BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        productService.updateRatingSummary(productId, totalReviews, averageRating);

        // Construct response
        String imageUrl = objectStorageService.getPublicUrl(product.getThumbnailKey());
        ReviewProductResponse productResponse = reviewMapper.toProductResponse(product, imageUrl);

        return reviewMapper.toResponse(savedReview, productResponse);
    }
}
