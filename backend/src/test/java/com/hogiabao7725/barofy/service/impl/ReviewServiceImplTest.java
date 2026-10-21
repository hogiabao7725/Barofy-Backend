package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.review.model.RatingSummary;
import com.hogiabao7725.barofy.dto.review.request.CreateReviewRequest;
import com.hogiabao7725.barofy.dto.review.request.UpdateReviewRequest;
import com.hogiabao7725.barofy.dto.review.response.ReviewItemResponse;
import com.hogiabao7725.barofy.dto.review.response.ReviewResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.Review;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.ReviewMapper;
import com.hogiabao7725.barofy.repository.ReviewRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.OrderService;
import com.hogiabao7725.barofy.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ProductService productService;

    @Mock
    private OrderService orderService;

    @Mock
    private ObjectStorageService objectStorageService;

    @Spy
    private ReviewMapper reviewMapper = Mappers.getMapper(ReviewMapper.class);

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private UUID userId;
    private UUID orderId;
    private UUID productId;
    private User sampleUser;
    private Order sampleOrder;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        orderId = UUID.randomUUID();
        productId = UUID.randomUUID();

        sampleUser = User.builder()
                .id(userId)
                .email("user@example.com")
                .name("John Doe")
                .build();

        sampleOrder = Order.builder()
                .id(orderId)
                .user(sampleUser)
                .orderNumber("ORD-20260320-ABC123")
                .status(OrderStatus.DELIVERED)
                .paymentMethod(PaymentMethod.COD)
                .paymentStatus(PaymentStatus.PAID)
                .totalAmount(BigDecimal.valueOf(100000))
                .firstItemName("Test Product")
                .firstItemImage("products/test.png")
                .build();

        Category sampleCategory = Category.builder()
                .id(UUID.randomUUID())
                .name("Apparel")
                .active(true)
                .build();

        sampleProduct = Product.builder()
                .id(productId)
                .name("Classic Shirt")
                .description("High quality cotton shirt")
                .price(BigDecimal.valueOf(100000))
                .category(sampleCategory)
                .thumbnailKey("products/shirt.png")
                .stock(50)
                .active(true)
                .averageRating(BigDecimal.ZERO)
                .totalReviews(0)
                .build();
    }

    private RatingSummary createRatingSummary(Long totalReviews, Double averageRating) {
        RatingSummary summary = mock(RatingSummary.class);
        when(summary.getTotalReviews()).thenReturn(totalReviews);
        when(summary.getAverageRating()).thenReturn(averageRating);
        return summary;
    }

    @Nested
    @DisplayName("createReview Tests")
    class CreateReviewTests {

        @Test
        @DisplayName("Successfully creates a review and updates product rating summary")
        void createReview_success() {
            // Arrange
            CreateReviewRequest request = new CreateReviewRequest(orderId, productId, 5, "Áo rất đẹp!");
            UUID reviewId = UUID.randomUUID();
            Instant now = Instant.now();

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(orderService.hasProduct(orderId, productId)).thenReturn(true);
            when(reviewRepository.existsByUserIdAndOrderIdAndProductId(userId, orderId, productId)).thenReturn(false);
            when(productService.getEntityById(productId)).thenReturn(sampleProduct);

            when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
                Review r = invocation.getArgument(0);
                r.setId(reviewId);
                ReflectionTestUtils.setField(r, "createdAt", now);
                ReflectionTestUtils.setField(r, "updatedAt", now);
                return r;
            });

            RatingSummary summary = mock(RatingSummary.class);
            when(summary.getTotalReviews()).thenReturn(1L);
            when(summary.getAverageRating()).thenReturn(5.0);
            when(reviewRepository.calculateRatingSummary(productId)).thenReturn(summary);
            when(objectStorageService.getPublicUrl("products/shirt.png")).thenReturn("https://pub-cdn.barofy.com/products/shirt.png");

            // Act
            ReviewResponse response = reviewService.createReview(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(reviewId);
            assertThat(response.orderId()).isEqualTo(orderId);
            assertThat(response.rating()).isEqualTo(5);
            assertThat(response.comment()).isEqualTo("Áo rất đẹp!");
            assertThat(response.createdAt()).isEqualTo(now);
            assertThat(response.updatedAt()).isEqualTo(now);

            assertThat(response.product()).isNotNull();
            assertThat(response.product().id()).isEqualTo(productId);
            assertThat(response.product().name()).isEqualTo("Classic Shirt");
            assertThat(response.product().imageUrl()).isEqualTo("https://pub-cdn.barofy.com/products/shirt.png");

            // Verify Review entity was saved with proper properties
            ArgumentCaptor<Review> reviewCaptor = ArgumentCaptor.forClass(Review.class);
            verify(reviewRepository).save(reviewCaptor.capture());
            Review savedReview = reviewCaptor.getValue();
            assertThat(savedReview.getUser()).isEqualTo(sampleUser);
            assertThat(savedReview.getOrder()).isEqualTo(sampleOrder);
            assertThat(savedReview.getProduct()).isEqualTo(sampleProduct);
            assertThat(savedReview.getRating()).isEqualTo(5);
            assertThat(savedReview.getComment()).isEqualTo("Áo rất đẹp!");

            // Verify Product rating summary update was called
            verify(productService).updateRatingSummary(productId, 1, new BigDecimal("5.00"));
        }

        @Test
        @DisplayName("Throws ORDER_NOT_DELIVERED when order is not DELIVERED")
        void createReview_throwsOrderNotDelivered_whenStatusIsNotDelivered() {
            // Arrange
            sampleOrder.setStatus(OrderStatus.SHIPPED);
            CreateReviewRequest request = new CreateReviewRequest(orderId, productId, 5, "Nice product");

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);

            // Act & Assert
            assertThatThrownBy(() -> reviewService.createReview(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.ORDER_NOT_DELIVERED));

            verify(orderService, never()).hasProduct(any(), any());
            verify(reviewRepository, never()).save(any());
            verify(productService, never()).updateRatingSummary(any(), any(), any());
        }

        @Test
        @DisplayName("Throws PRODUCT_NOT_IN_ORDER when product was not in the specified order")
        void createReview_throwsProductNotInOrder_whenProductNotInOrder() {
            // Arrange
            CreateReviewRequest request = new CreateReviewRequest(orderId, productId, 4, "Not bought");

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(orderService.hasProduct(orderId, productId)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> reviewService.createReview(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.PRODUCT_NOT_IN_ORDER));

            verify(reviewRepository, never()).existsByUserIdAndOrderIdAndProductId(any(), any(), any());
            verify(reviewRepository, never()).save(any());
            verify(productService, never()).updateRatingSummary(any(), any(), any());
        }

        @Test
        @DisplayName("Throws REVIEW_ALREADY_EXISTS when product has already been reviewed for this order")
        void createReview_throwsReviewAlreadyExists_whenAlreadyReviewed() {
            // Arrange
            CreateReviewRequest request = new CreateReviewRequest(orderId, productId, 5, "Duplicate review");

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(orderService.hasProduct(orderId, productId)).thenReturn(true);
            when(reviewRepository.existsByUserIdAndOrderIdAndProductId(userId, orderId, productId)).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> reviewService.createReview(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.REVIEW_ALREADY_EXISTS));

            verify(productService, never()).getEntityById(any());
            verify(reviewRepository, never()).save(any());
            verify(productService, never()).updateRatingSummary(any(), any(), any());
        }

        @Test
        @DisplayName("Throws PRODUCT_NOT_FOUND when product does not exist in repository")
        void createReview_throwsProductNotFound_whenProductDoesNotExist() {
            // Arrange
            CreateReviewRequest request = new CreateReviewRequest(orderId, productId, 5, "Good");

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(orderService.hasProduct(orderId, productId)).thenReturn(true);
            when(reviewRepository.existsByUserIdAndOrderIdAndProductId(userId, orderId, productId)).thenReturn(false);
            when(productService.getEntityById(productId)).thenThrow(new AppException(ErrorCode.PRODUCT_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> reviewService.createReview(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));

            verify(reviewRepository, never()).save(any());
            verify(productService, never()).updateRatingSummary(any(), any(), any());
        }

        @Test
        @DisplayName("Successfully creates a review when RatingSummary returns null values (fallback to 0)")
        void createReview_success_withNullRatingSummary() {
            // Arrange
            CreateReviewRequest request = new CreateReviewRequest(orderId, productId, 3, null);
            UUID reviewId = UUID.randomUUID();

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(orderService.hasProduct(orderId, productId)).thenReturn(true);
            when(reviewRepository.existsByUserIdAndOrderIdAndProductId(userId, orderId, productId)).thenReturn(false);
            when(productService.getEntityById(productId)).thenReturn(sampleProduct);

            when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
                Review r = invocation.getArgument(0);
                r.setId(reviewId);
                return r;
            });

            when(reviewRepository.calculateRatingSummary(productId)).thenReturn(null);
            when(objectStorageService.getPublicUrl("products/shirt.png")).thenReturn("https://pub-cdn.barofy.com/products/shirt.png");

            // Act
            ReviewResponse response = reviewService.createReview(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.comment()).isNull();
            verify(productService).updateRatingSummary(productId, 0, new BigDecimal("0.00"));
        }
    }

    @Nested
    @DisplayName("getReviewsByOrderId Tests")
    class GetReviewsByOrderIdTests {

        @Test
        @DisplayName("Successfully retrieves list of reviews for an order")
        void getReviewsByOrderId_success() {
            // Arrange
            UUID reviewId = UUID.randomUUID();
            Instant now = Instant.now();

            Review review = Review.builder()
                    .id(reviewId)
                    .user(sampleUser)
                    .order(sampleOrder)
                    .product(sampleProduct)
                    .rating(5)
                    .comment("Tuyệt vời")
                    .build();
            ReflectionTestUtils.setField(review, "createdAt", now);
            ReflectionTestUtils.setField(review, "updatedAt", now);

            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(reviewRepository.findAllByOrderIdAndUserIdOrderByCreatedAtAsc(orderId, userId))
                    .thenReturn(List.of(review));
            when(objectStorageService.getPublicUrl("products/shirt.png"))
                    .thenReturn("https://pub-cdn.barofy.com/products/shirt.png");

            // Act
            List<ReviewResponse> result = reviewService.getReviewsByOrderId(userId, orderId);

            // Assert
            assertThat(result).hasSize(1);
            ReviewResponse response = result.getFirst();
            assertThat(response.id()).isEqualTo(reviewId);
            assertThat(response.orderId()).isEqualTo(orderId);
            assertThat(response.rating()).isEqualTo(5);
            assertThat(response.comment()).isEqualTo("Tuyệt vời");
            assertThat(response.createdAt()).isEqualTo(now);
            assertThat(response.updatedAt()).isEqualTo(now);
            assertThat(response.product()).isNotNull();
            assertThat(response.product().id()).isEqualTo(productId);
            assertThat(response.product().name()).isEqualTo("Classic Shirt");
            assertThat(response.product().imageUrl()).isEqualTo("https://pub-cdn.barofy.com/products/shirt.png");

            verify(orderService).getEntityByIdAndUserId(orderId, userId);
            verify(reviewRepository).findAllByOrderIdAndUserIdOrderByCreatedAtAsc(orderId, userId);
        }

        @Test
        @DisplayName("Throws ORDER_NOT_FOUND when order does not belong to user or does not exist")
        void getReviewsByOrderId_throwsOrderNotFound_whenOrderNotBelongToUser() {
            // Arrange
            when(orderService.getEntityByIdAndUserId(orderId, userId))
                    .thenThrow(new AppException(ErrorCode.ORDER_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> reviewService.getReviewsByOrderId(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.ORDER_NOT_FOUND));

            verify(reviewRepository, never()).findAllByOrderIdAndUserIdOrderByCreatedAtAsc(any(), any());
        }

        @Test
        @DisplayName("Returns empty list when order has no reviews yet")
        void getReviewsByOrderId_returnsEmptyList_whenNoReviewsYet() {
            // Arrange
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(sampleOrder);
            when(reviewRepository.findAllByOrderIdAndUserIdOrderByCreatedAtAsc(orderId, userId))
                    .thenReturn(List.of());

            // Act
            List<ReviewResponse> result = reviewService.getReviewsByOrderId(userId, orderId);

            // Assert
            assertThat(result).isNotNull().isEmpty();
            verify(reviewRepository).findAllByOrderIdAndUserIdOrderByCreatedAtAsc(orderId, userId);
        }
    }

    @Nested
    @DisplayName("updateReview Tests")
    class UpdateReviewTests {

        private UUID reviewId;
        private Review existingReview;

        @BeforeEach
        void setUp() {
            reviewId = UUID.randomUUID();
            Instant now = Instant.now();

            existingReview = Review.builder()
                    .id(reviewId)
                    .user(sampleUser)
                    .order(sampleOrder)
                    .product(sampleProduct)
                    .rating(3)
                    .comment("Khá ổn")
                    .build();
            ReflectionTestUtils.setField(existingReview, "createdAt", now);
            ReflectionTestUtils.setField(existingReview, "updatedAt", now);
        }

        @Test
        @DisplayName("Successfully updates review rating and comment, and recalculates product rating summary")
        void updateReview_success() {
            // Arrange
            UpdateReviewRequest request = new UpdateReviewRequest(5, "Đã sửa thành rất hài lòng");
            RatingSummary updatedSummary = createRatingSummary(1L, 5.0);

            when(reviewRepository.findByIdAndUserId(reviewId, userId)).thenReturn(Optional.of(existingReview));
            when(reviewRepository.calculateRatingSummary(productId)).thenReturn(updatedSummary);
            when(objectStorageService.getPublicUrl("products/shirt.png"))
                    .thenReturn("https://pub-cdn.barofy.com/products/shirt.png");

            // Act
            ReviewResponse response = reviewService.updateReview(userId, reviewId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(reviewId);
            assertThat(response.rating()).isEqualTo(5);
            assertThat(response.comment()).isEqualTo("Đã sửa thành rất hài lòng");
            assertThat(existingReview.getRating()).isEqualTo(5);
            assertThat(existingReview.getComment()).isEqualTo("Đã sửa thành rất hài lòng");

            verify(reviewRepository).findByIdAndUserId(reviewId, userId);
            verify(reviewRepository).calculateRatingSummary(productId);
            verify(productService).updateRatingSummary(productId, 1, new BigDecimal("5.00"));
        }

        @Test
        @DisplayName("Throws REVIEW_NOT_FOUND when review does not exist or does not belong to user")
        void updateReview_throwsReviewNotFound_whenReviewNotFoundOrNotOwned() {
            // Arrange
            UpdateReviewRequest request = new UpdateReviewRequest(4, "Bình luận");
            when(reviewRepository.findByIdAndUserId(reviewId, userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> reviewService.updateReview(userId, reviewId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.REVIEW_NOT_FOUND));

            verify(reviewRepository).findByIdAndUserId(reviewId, userId);
            verify(reviewRepository, never()).calculateRatingSummary(any());
            verify(productService, never()).updateRatingSummary(any(), any(), any());
        }

        @Test
        @DisplayName("Successfully updates review with null comment")
        void updateReview_success_withNullComment() {
            // Arrange
            UpdateReviewRequest request = new UpdateReviewRequest(4, null);
            RatingSummary updatedSummary = createRatingSummary(1L, 4.0);

            when(reviewRepository.findByIdAndUserId(reviewId, userId)).thenReturn(Optional.of(existingReview));
            when(reviewRepository.calculateRatingSummary(productId)).thenReturn(updatedSummary);
            when(objectStorageService.getPublicUrl("products/shirt.png"))
                    .thenReturn("https://pub-cdn.barofy.com/products/shirt.png");

            // Act
            ReviewResponse response = reviewService.updateReview(userId, reviewId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.rating()).isEqualTo(4);
            assertThat(response.comment()).isNull();
            assertThat(existingReview.getRating()).isEqualTo(4);
            assertThat(existingReview.getComment()).isNull();

            verify(productService).updateRatingSummary(productId, 1, new BigDecimal("4.00"));
        }
    }

    @Nested
    @DisplayName("deleteReview Tests")
    class DeleteReviewTests {

        private UUID reviewId;
        private Review existingReview;

        @BeforeEach
        void setUp() {
            reviewId = UUID.randomUUID();
            existingReview = Review.builder()
                    .id(reviewId)
                    .user(sampleUser)
                    .order(sampleOrder)
                    .product(sampleProduct)
                    .rating(5)
                    .comment("Rất tuyệt vời")
                    .build();
        }

        @Test
        @DisplayName("Successfully deletes review and updates product rating summary with remaining reviews")
        void deleteReview_success() {
            // Arrange
            RatingSummary remainingSummary = createRatingSummary(2L, 4.5);

            when(reviewRepository.findByIdAndUserId(reviewId, userId)).thenReturn(Optional.of(existingReview));
            when(reviewRepository.calculateRatingSummary(productId)).thenReturn(remainingSummary);

            // Act
            reviewService.deleteReview(userId, reviewId);

            // Assert
            verify(reviewRepository).findByIdAndUserId(reviewId, userId);
            verify(reviewRepository).delete(existingReview);
            verify(reviewRepository).calculateRatingSummary(productId);
            verify(productService).updateRatingSummary(productId, 2, new BigDecimal("4.50"));
        }

        @Test
        @DisplayName("Successfully deletes review and resets product rating to 0 when last review deleted")
        void deleteReview_success_resetsProductRating_whenLastReviewDeleted() {
            // Arrange
            RatingSummary emptySummary = createRatingSummary(0L, 0.0);

            when(reviewRepository.findByIdAndUserId(reviewId, userId)).thenReturn(Optional.of(existingReview));
            when(reviewRepository.calculateRatingSummary(productId)).thenReturn(emptySummary);

            // Act
            reviewService.deleteReview(userId, reviewId);

            // Assert
            verify(reviewRepository).findByIdAndUserId(reviewId, userId);
            verify(reviewRepository).delete(existingReview);
            verify(reviewRepository).calculateRatingSummary(productId);
            verify(productService).updateRatingSummary(productId, 0, new BigDecimal("0.00"));
        }

        @Test
        @DisplayName("Throws REVIEW_NOT_FOUND when review does not exist or does not belong to user")
        void deleteReview_throwsReviewNotFound_whenNotFoundOrNotOwned() {
            // Arrange
            when(reviewRepository.findByIdAndUserId(reviewId, userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> reviewService.deleteReview(userId, reviewId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.REVIEW_NOT_FOUND));

            verify(reviewRepository).findByIdAndUserId(reviewId, userId);
            verify(reviewRepository, never()).delete(any());
            verify(reviewRepository, never()).calculateRatingSummary(any());
            verify(productService, never()).updateRatingSummary(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("getProductReviews Tests")
    class GetProductReviewsTests {

        @Test
        @DisplayName("Successfully retrieves public reviews for active product with reviewer details")
        void getProductReviews_success() {
            // Arrange
            UUID reviewId = UUID.randomUUID();
            Instant now = Instant.now();

            sampleUser.setImageKey("avatars/john.png");

            Review review = Review.builder()
                    .id(reviewId)
                    .user(sampleUser)
                    .order(sampleOrder)
                    .product(sampleProduct)
                    .rating(5)
                    .comment("Sản phẩm rất tốt")
                    .build();
            ReflectionTestUtils.setField(review, "createdAt", now);

            when(productService.getEntityById(productId)).thenReturn(sampleProduct);
            when(reviewRepository.findAllByProductIdOrderByCreatedAtDesc(productId)).thenReturn(List.of(review));
            when(objectStorageService.getPublicUrl("avatars/john.png")).thenReturn("https://pub-cdn.barofy.com/avatars/john.png");

            // Act
            List<ReviewItemResponse> result = reviewService.getProductReviews(productId);

            // Assert
            assertThat(result).hasSize(1);
            ReviewItemResponse item = result.getFirst();
            assertThat(item.id()).isEqualTo(reviewId);
            assertThat(item.rating()).isEqualTo(5);
            assertThat(item.comment()).isEqualTo("Sản phẩm rất tốt");
            assertThat(item.createdAt()).isEqualTo(now);
            assertThat(item.reviewer()).isNotNull();
            assertThat(item.reviewer().id()).isEqualTo(userId);
            assertThat(item.reviewer().fullName()).isEqualTo("John Doe");
            assertThat(item.reviewer().avatarUrl()).isEqualTo("https://pub-cdn.barofy.com/avatars/john.png");

            verify(productService).getEntityById(productId);
            verify(reviewRepository).findAllByProductIdOrderByCreatedAtDesc(productId);
        }

        @Test
        @DisplayName("Successfully retrieves reviews when reviewer has no avatar")
        void getProductReviews_success_whenUserHasNoAvatar() {
            // Arrange
            UUID reviewId = UUID.randomUUID();
            Instant now = Instant.now();

            sampleUser.setImageKey(null);

            Review review = Review.builder()
                    .id(reviewId)
                    .user(sampleUser)
                    .order(sampleOrder)
                    .product(sampleProduct)
                    .rating(4)
                    .comment("Giao hàng nhanh")
                    .build();
            ReflectionTestUtils.setField(review, "createdAt", now);

            when(productService.getEntityById(productId)).thenReturn(sampleProduct);
            when(reviewRepository.findAllByProductIdOrderByCreatedAtDesc(productId)).thenReturn(List.of(review));

            // Act
            List<ReviewItemResponse> result = reviewService.getProductReviews(productId);

            // Assert
            assertThat(result).hasSize(1);
            ReviewItemResponse item = result.getFirst();
            assertThat(item.reviewer().avatarUrl()).isNull();
            verify(objectStorageService, never()).getPublicUrl(any());
        }

        @Test
        @DisplayName("Throws PRODUCT_NOT_FOUND when product does not exist")
        void getProductReviews_throwsProductNotFound_whenProductDoesNotExist() {
            // Arrange
            when(productService.getEntityById(productId))
                    .thenThrow(new AppException(ErrorCode.PRODUCT_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> reviewService.getProductReviews(productId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));

            verify(reviewRepository, never()).findAllByProductIdOrderByCreatedAtDesc(any());
        }

        @Test
        @DisplayName("Throws PRODUCT_NOT_FOUND when product is inactive")
        void getProductReviews_throwsProductNotFound_whenProductIsInactive() {
            // Arrange
            sampleProduct.setActive(false);
            when(productService.getEntityById(productId)).thenReturn(sampleProduct);

            // Act & Assert
            assertThatThrownBy(() -> reviewService.getProductReviews(productId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));

            verify(reviewRepository, never()).findAllByProductIdOrderByCreatedAtDesc(any());
        }

        @Test
        @DisplayName("Returns empty list when active product has no reviews")
        void getProductReviews_returnsEmptyList_whenNoReviews() {
            // Arrange
            when(productService.getEntityById(productId)).thenReturn(sampleProduct);
            when(reviewRepository.findAllByProductIdOrderByCreatedAtDesc(productId)).thenReturn(List.of());

            // Act
            List<ReviewItemResponse> result = reviewService.getProductReviews(productId);

            // Assert
            assertThat(result).isNotNull().isEmpty();
            verify(reviewRepository).findAllByProductIdOrderByCreatedAtDesc(productId);
        }
    }
}
