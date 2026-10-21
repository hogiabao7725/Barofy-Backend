package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.review.model.RatingSummary;
import com.hogiabao7725.barofy.dto.review.request.CreateReviewRequest;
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
}
