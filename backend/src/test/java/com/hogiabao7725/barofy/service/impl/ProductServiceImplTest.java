package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.category.response.CategoryBriefResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductImageResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.ProductImage;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.ProductMapper;
import com.hogiabao7725.barofy.repository.CategoryRepository;
import com.hogiabao7725.barofy.repository.ProductImageRepository;
import com.hogiabao7725.barofy.repository.ProductRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductServiceImpl Unit Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductImageRepository productImageRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ObjectStorageService objectStorageService;

    @InjectMocks
    private ProductServiceImpl productService;

    @Nested
    @DisplayName("createProduct()")
    class CreateProductTests {

        @Test
        @DisplayName("Should create product successfully with multiple images and correct thumbnail key")
        void shouldCreateProductSuccessfully() {
            UUID categoryId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            Instant now = Instant.now();

            Category category = Category.builder()
                    .id(categoryId)
                    .name("Electronics")
                    .build();

            AdminProductRequest request = new AdminProductRequest(
                    "  Wireless Headphone  ",
                    "  High quality sound  ",
                    new BigDecimal("2500000"),
                    50,
                    categoryId.toString(),
                    List.of("products/headphone-1.png", "products/headphone-2.png"),
                    true
            );

            Product savedProduct = Product.builder()
                    .id(productId)
                    .name("Wireless Headphone")
                    .description("High quality sound")
                    .price(new BigDecimal("2500000"))
                    .stock(50)
                    .category(category)
                    .thumbnailKey("products/headphone-1.png")
                    .isActive(true)
                    .averageRating(BigDecimal.ZERO)
                    .totalReviews(0)
                    .build();

            List<ProductImage> savedImages = List.of(
                    ProductImage.builder()
                            .id(UUID.randomUUID())
                            .product(savedProduct)
                            .imageKey("products/headphone-1.png")
                            .position(0)
                            .build(),
                    ProductImage.builder()
                            .id(UUID.randomUUID())
                            .product(savedProduct)
                            .imageKey("products/headphone-2.png")
                            .position(1)
                            .build()
            );

            CategoryBriefResponse categoryBrief = new CategoryBriefResponse(categoryId, "Electronics");
            List<ProductImageResponse> imageResponses = List.of(
                    new ProductImageResponse("products/headphone-1.png", "https://cdn.example.com/products/headphone-1.png"),
                    new ProductImageResponse("products/headphone-2.png", "https://cdn.example.com/products/headphone-2.png")
            );

            AdminProductDetailResponse expectedResponse = new AdminProductDetailResponse(
                    productId,
                    "Wireless Headphone",
                    "High quality sound",
                    categoryBrief,
                    new BigDecimal("2500000"),
                    50,
                    imageResponses,
                    true,
                    BigDecimal.ZERO,
                    0,
                    now,
                    now
            );

            Product productToSave = Product.builder()
                    .name("Wireless Headphone")
                    .description("High quality sound")
                    .price(new BigDecimal("2500000"))
                    .stock(50)
                    .isActive(true)
                    .build();

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
            when(productMapper.toEntity(request)).thenReturn(productToSave);
            when(productRepository.save(productToSave)).thenReturn(savedProduct);
            when(productImageRepository.saveAll(anyList())).thenReturn(savedImages);
            when(objectStorageService.getPublicUrl("products/headphone-1.png"))
                    .thenReturn("https://cdn.example.com/products/headphone-1.png");
            when(objectStorageService.getPublicUrl("products/headphone-2.png"))
                    .thenReturn("https://cdn.example.com/products/headphone-2.png");
            when(productMapper.toAdminDetailResponse(eq(savedProduct), eq(imageResponses)))
                    .thenReturn(expectedResponse);

            AdminProductDetailResponse actualResponse = productService.createProduct(request);

            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.id()).isEqualTo(productId);
            assertThat(actualResponse.name()).isEqualTo("Wireless Headphone");
            assertThat(actualResponse.category().name()).isEqualTo("Electronics");
            assertThat(actualResponse.images()).hasSize(2);

            verify(productMapper).toEntity(request);
            assertThat(productToSave.getCategory()).isEqualTo(category);
            assertThat(productToSave.getThumbnailKey()).isEqualTo("products/headphone-1.png");
            verify(productRepository).save(productToSave);
            verify(productMapper).toAdminDetailResponse(savedProduct, imageResponses);

            // Verify image positions
            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<ProductImage>> imagesCaptor = ArgumentCaptor.forClass(List.class);
            verify(productImageRepository).saveAll(imagesCaptor.capture());
            List<ProductImage> capturedImages = imagesCaptor.getValue();
            assertThat(capturedImages).hasSize(2);
            assertThat(capturedImages.get(0).getPosition()).isEqualTo(0);
            assertThat(capturedImages.get(0).getImageKey()).isEqualTo("products/headphone-1.png");
            assertThat(capturedImages.get(1).getPosition()).isEqualTo(1);
            assertThat(capturedImages.get(1).getImageKey()).isEqualTo("products/headphone-2.png");
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when categoryId is an invalid UUID format")
        void shouldThrowWhenCategoryIdIsInvalidUuidFormat() {
            AdminProductRequest request = new AdminProductRequest(
                    "Wireless Headphone",
                    "High quality sound",
                    new BigDecimal("2500000"),
                    50,
                    "invalid-uuid-format",
                    List.of("products/headphone-1.png"),
                    true
            );

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryRepository, never()).findById(any());
            verify(productRepository, never()).save(any());
            verify(productImageRepository, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when categoryId does not exist in database")
        void shouldThrowWhenCategoryNotFoundInDatabase() {
            UUID categoryId = UUID.randomUUID();
            AdminProductRequest request = new AdminProductRequest(
                    "Wireless Headphone",
                    "High quality sound",
                    new BigDecimal("2500000"),
                    50,
                    categoryId.toString(),
                    List.of("products/headphone-1.png"),
                    true
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryRepository).findById(categoryId);
            verify(productRepository, never()).save(any());
            verify(productImageRepository, never()).saveAll(any());
        }
    }
}
