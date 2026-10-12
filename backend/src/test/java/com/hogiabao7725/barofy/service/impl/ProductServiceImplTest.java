package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.category.response.CategoryBriefResponse;
import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductImageResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.ProductImage;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.ProductMapper;
import com.hogiabao7725.barofy.repository.ProductImageRepository;
import com.hogiabao7725.barofy.repository.ProductRepository;
import com.hogiabao7725.barofy.service.CategoryService;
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
import java.util.Collections;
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
    private CategoryService categoryService;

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
                    "Wireless Headphone",
                    "High quality sound",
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
                    .active(true)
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
                    .active(true)
                    .build();

            when(categoryService.getEntityById(categoryId)).thenReturn(category);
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

            verifyNoInteractions(categoryService);
            verify(productRepository, never()).save(any());
            verify(productImageRepository, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when category does not exist in database")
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

            when(categoryService.getEntityById(categoryId))
                    .thenThrow(new AppException(ErrorCode.CATEGORY_NOT_FOUND));

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryService).getEntityById(categoryId);
            verify(productRepository, never()).save(any());
            verify(productImageRepository, never()).saveAll(any());
        }
    }

    @Nested
    @DisplayName("getAllProductsForAdmin()")
    class GetAllProductsForAdminTests {

        @Test
        @DisplayName("Should return list of products with fast single-table query and without querying product_images")
        void shouldReturnListOfProductsWithSingleTableQuery() {
            UUID prodId1 = UUID.randomUUID();
            UUID prodId2 = UUID.randomUUID();
            Instant now = Instant.now();

            Category category = Category.builder().id(UUID.randomUUID()).name("Electronics").build();

            Product prod1 = Product.builder().id(prodId1).name("Product 1").thumbnailKey("thumb1.png").category(category).build();
            Product prod2 = Product.builder().id(prodId2).name("Product 2").thumbnailKey("thumb2.png").category(category).build();

            AdminProductSummaryResponse response1 = new AdminProductSummaryResponse(
                    prodId1, "Product 1", new CategoryBriefResponse(category.getId(), "Electronics"),
                    new BigDecimal("100"), 10, "https://cdn.example.com/thumb1.png",
                    true, BigDecimal.ZERO, 0, now, now
            );

            AdminProductSummaryResponse response2 = new AdminProductSummaryResponse(
                    prodId2, "Product 2", new CategoryBriefResponse(category.getId(), "Electronics"),
                    new BigDecimal("200"), 20, "https://cdn.example.com/thumb2.png",
                    true, BigDecimal.ZERO, 0, now, now
            );

            when(productRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of(prod1, prod2));
            when(objectStorageService.getPublicUrl("thumb1.png")).thenReturn("https://cdn.example.com/thumb1.png");
            when(objectStorageService.getPublicUrl("thumb2.png")).thenReturn("https://cdn.example.com/thumb2.png");

            when(productMapper.toAdminSummaryResponse(prod1, "https://cdn.example.com/thumb1.png")).thenReturn(response1);
            when(productMapper.toAdminSummaryResponse(prod2, "https://cdn.example.com/thumb2.png")).thenReturn(response2);

            List<AdminProductSummaryResponse> results = productService.getAllProductsForAdmin();

            assertThat(results).hasSize(2);
            assertThat(results.get(0).name()).isEqualTo("Product 1");
            assertThat(results.get(0).imageUrl()).isEqualTo("https://cdn.example.com/thumb1.png");
            assertThat(results.get(1).name()).isEqualTo("Product 2");
            assertThat(results.get(1).imageUrl()).isEqualTo("https://cdn.example.com/thumb2.png");

            verify(productRepository, times(1)).findAllByOrderByUpdatedAtDesc();
            verifyNoInteractions(productImageRepository);
        }

        @Test
        @DisplayName("Should return empty list when no products exist without querying storage or mapper")
        void shouldReturnEmptyListWhenNoProductsExist() {
            when(productRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of());

            List<AdminProductSummaryResponse> results = productService.getAllProductsForAdmin();

            assertThat(results).isEmpty();
            verify(productRepository, times(1)).findAllByOrderByUpdatedAtDesc();
            verifyNoInteractions(productImageRepository);
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(productMapper);
        }
    }

    @Nested
    @DisplayName("getActiveProducts()")
    class GetActiveProductsTests {

        @Test
        @DisplayName("Should return list of active products with active category ordered by createdAt desc")
        void shouldReturnListOfActiveProducts() {
            UUID prodId1 = UUID.randomUUID();
            UUID prodId2 = UUID.randomUUID();

            Category category = Category.builder()
                    .id(UUID.randomUUID())
                    .name("Electronics")
                    .active(true)
                    .build();

            Product prod1 = Product.builder()
                    .id(prodId1)
                    .name("Headphone")
                    .category(category)
                    .price(new BigDecimal("2500000"))
                    .stock(50)
                    .thumbnailKey("products/h1.png")
                    .active(true)
                    .averageRating(new BigDecimal("4.80"))
                    .totalReviews(20)
                    .build();

            Product prod2 = Product.builder()
                    .id(prodId2)
                    .name("Keyboard")
                    .category(category)
                    .price(new BigDecimal("1200000"))
                    .stock(30)
                    .thumbnailKey("products/k1.png")
                    .active(true)
                    .averageRating(new BigDecimal("4.50"))
                    .totalReviews(10)
                    .build();

            CategoryBriefResponse categoryBrief = new CategoryBriefResponse(category.getId(), "Electronics");

            ProductSummaryResponse res1 = new ProductSummaryResponse(
                    prodId1, "Headphone", categoryBrief, new BigDecimal("2500000"), 50,
                    "https://cdn.example.com/h1.png", new BigDecimal("4.80"), 20
            );
            ProductSummaryResponse res2 = new ProductSummaryResponse(
                    prodId2, "Keyboard", categoryBrief, new BigDecimal("1200000"), 30,
                    "https://cdn.example.com/k1.png", new BigDecimal("4.50"), 10
            );

            when(productRepository.findAllByActiveTrueAndCategoryActiveTrueOrderByCreatedAtDesc())
                    .thenReturn(List.of(prod1, prod2));
            when(objectStorageService.getPublicUrl("products/h1.png")).thenReturn("https://cdn.example.com/h1.png");
            when(objectStorageService.getPublicUrl("products/k1.png")).thenReturn("https://cdn.example.com/k1.png");
            when(productMapper.toSummaryResponse(prod1, "https://cdn.example.com/h1.png")).thenReturn(res1);
            when(productMapper.toSummaryResponse(prod2, "https://cdn.example.com/k1.png")).thenReturn(res2);

            List<ProductSummaryResponse> results = productService.getActiveProducts();

            assertThat(results).hasSize(2);
            assertThat(results.get(0).name()).isEqualTo("Headphone");
            assertThat(results.get(0).imageUrl()).isEqualTo("https://cdn.example.com/h1.png");
            assertThat(results.get(1).name()).isEqualTo("Keyboard");
            assertThat(results.get(1).imageUrl()).isEqualTo("https://cdn.example.com/k1.png");

            verify(productRepository, times(1)).findAllByActiveTrueAndCategoryActiveTrueOrderByCreatedAtDesc();
            verifyNoInteractions(productImageRepository);
        }

        @Test
        @DisplayName("Should return empty list when no active products exist")
        void shouldReturnEmptyListWhenNoActiveProductsExist() {
            when(productRepository.findAllByActiveTrueAndCategoryActiveTrueOrderByCreatedAtDesc())
                    .thenReturn(Collections.emptyList());

            List<ProductSummaryResponse> results = productService.getActiveProducts();

            assertThat(results).isEmpty();
            verify(productRepository, times(1)).findAllByActiveTrueAndCategoryActiveTrueOrderByCreatedAtDesc();
            verifyNoInteractions(productImageRepository);
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(productMapper);
        }
    }

    @Nested
    @DisplayName("getActiveProductById()")
    class GetActiveProductByIdTests {

        @Test
        @DisplayName("Should return active product detail with image urls when product and category are active")
        void shouldReturnProductDetailWhenProductAndCategoryAreActive() {
            UUID productId = UUID.randomUUID();
            UUID categoryId = UUID.randomUUID();

            Category category = Category.builder()
                    .id(categoryId)
                    .name("Electronics")
                    .active(true)
                    .build();

            Product product = Product.builder()
                    .id(productId)
                    .name("Wireless Headphone")
                    .description("Premium sound")
                    .price(new BigDecimal("2500000"))
                    .stock(30)
                    .thumbnailKey("products/h1.png")
                    .category(category)
                    .active(true)
                    .averageRating(new BigDecimal("4.80"))
                    .totalReviews(25)
                    .build();

            ProductImage img1 = ProductImage.builder()
                    .id(UUID.randomUUID())
                    .product(product)
                    .imageKey("products/h1.png")
                    .position(0)
                    .build();
            ProductImage img2 = ProductImage.builder()
                    .id(UUID.randomUUID())
                    .product(product)
                    .imageKey("products/h2.png")
                    .position(1)
                    .build();

            List<String> imageUrls = List.of(
                    "https://cdn.example.com/h1.png",
                    "https://cdn.example.com/h2.png"
            );

            ProductDetailResponse expectedResponse = new ProductDetailResponse(
                    productId,
                    "Wireless Headphone",
                    "Premium sound",
                    new CategoryBriefResponse(categoryId, "Electronics"),
                    new BigDecimal("2500000"),
                    30,
                    imageUrls,
                    new BigDecimal("4.80"),
                    25
            );

            when(productRepository.findByIdAndActiveTrueAndCategoryActiveTrue(productId))
                    .thenReturn(Optional.of(product));
            when(productImageRepository.findAllByProductIdOrderByPositionAsc(productId))
                    .thenReturn(List.of(img1, img2));
            when(objectStorageService.getPublicUrl("products/h1.png")).thenReturn("https://cdn.example.com/h1.png");
            when(objectStorageService.getPublicUrl("products/h2.png")).thenReturn("https://cdn.example.com/h2.png");
            when(productMapper.toDetailResponse(product, imageUrls)).thenReturn(expectedResponse);

            ProductDetailResponse actualResponse = productService.getActiveProductById(productId);

            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.id()).isEqualTo(productId);
            assertThat(actualResponse.name()).isEqualTo("Wireless Headphone");
            assertThat(actualResponse.imageUrls()).containsExactly(
                    "https://cdn.example.com/h1.png",
                    "https://cdn.example.com/h2.png"
            );

            verify(productRepository, times(1)).findByIdAndActiveTrueAndCategoryActiveTrue(productId);
            verify(productImageRepository, times(1)).findAllByProductIdOrderByPositionAsc(productId);
            verify(productMapper, times(1)).toDetailResponse(product, imageUrls);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when product does not exist or is inactive")
        void shouldThrowWhenProductNotFoundOrInactive() {
            UUID productId = UUID.randomUUID();

            when(productRepository.findByIdAndActiveTrueAndCategoryActiveTrue(productId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getActiveProductById(productId))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

            verify(productRepository, times(1)).findByIdAndActiveTrueAndCategoryActiveTrue(productId);
            verifyNoInteractions(productImageRepository);
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(productMapper);
        }
    }

    @Nested
    @DisplayName("getActiveEntityById()")
    class GetActiveEntityByIdTests {

        @Test
        @DisplayName("Should return active Product entity when found")
        void shouldReturnProductWhenFound() {
            UUID productId = UUID.randomUUID();
            Product product = Product.builder()
                    .id(productId)
                    .name("Active Product")
                    .active(true)
                    .build();

            when(productRepository.findByIdAndActiveTrueAndCategoryActiveTrue(productId))
                    .thenReturn(Optional.of(product));

            Product result = productService.getActiveEntityById(productId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(productId);
            assertThat(result.getName()).isEqualTo("Active Product");
            verify(productRepository, times(1)).findByIdAndActiveTrueAndCategoryActiveTrue(productId);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when product does not exist or is inactive")
        void shouldThrowWhenNotFound() {
            UUID productId = UUID.randomUUID();

            when(productRepository.findByIdAndActiveTrueAndCategoryActiveTrue(productId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getActiveEntityById(productId))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

            verify(productRepository, times(1)).findByIdAndActiveTrueAndCategoryActiveTrue(productId);
        }
    }

    @Nested
    @DisplayName("getProductByIdForAdmin()")
    class GetProductByIdForAdminTests {

        @Test
        @DisplayName("Should return admin product detail when product exists")
        void shouldReturnProductDetailWhenProductExists() {
            UUID productId = UUID.randomUUID();
            Instant now = Instant.now();

            Category category = Category.builder()
                    .id(UUID.randomUUID())
                    .name("Electronics")
                    .build();

            Product product = Product.builder()
                    .id(productId)
                    .name("Wireless Headphone")
                    .description("Premium sound")
                    .price(new BigDecimal("2500000"))
                    .stock(30)
                    .thumbnailKey("products/h1.png")
                    .category(category)
                    .active(true)
                    .averageRating(new BigDecimal("4.80"))
                    .totalReviews(25)
                    .build();

            ProductImage img1 = ProductImage.builder()
                    .id(UUID.randomUUID())
                    .product(product)
                    .imageKey("products/h1.png")
                    .position(0)
                    .build();
            ProductImage img2 = ProductImage.builder()
                    .id(UUID.randomUUID())
                    .product(product)
                    .imageKey("products/h2.png")
                    .position(1)
                    .build();

            List<ProductImageResponse> imageResponses = List.of(
                    new ProductImageResponse("products/h1.png", "https://cdn.example.com/products/h1.png"),
                    new ProductImageResponse("products/h2.png", "https://cdn.example.com/products/h2.png")
            );

            AdminProductDetailResponse expectedResponse = new AdminProductDetailResponse(
                    productId,
                    "Wireless Headphone",
                    "Premium sound",
                    new CategoryBriefResponse(category.getId(), "Electronics"),
                    new BigDecimal("2500000"),
                    30,
                    imageResponses,
                    true,
                    new BigDecimal("4.80"),
                    25,
                    now,
                    now
            );

            when(productRepository.findWithCategoryById(productId)).thenReturn(Optional.of(product));
            when(productImageRepository.findAllByProductIdOrderByPositionAsc(productId)).thenReturn(List.of(img1, img2));
            when(objectStorageService.getPublicUrl("products/h1.png")).thenReturn("https://cdn.example.com/products/h1.png");
            when(objectStorageService.getPublicUrl("products/h2.png")).thenReturn("https://cdn.example.com/products/h2.png");
            when(productMapper.toAdminDetailResponse(product, imageResponses)).thenReturn(expectedResponse);

            AdminProductDetailResponse result = productService.getProductByIdForAdmin(productId);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(productId);
            assertThat(result.name()).isEqualTo("Wireless Headphone");
            assertThat(result.images()).hasSize(2);
            assertThat(result.isActive()).isTrue();

            verify(productRepository, times(1)).findWithCategoryById(productId);
            verify(productImageRepository, times(1)).findAllByProductIdOrderByPositionAsc(productId);
            verify(productMapper, times(1)).toAdminDetailResponse(product, imageResponses);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when product does not exist")
        void shouldThrowWhenProductNotFound() {
            UUID productId = UUID.randomUUID();

            when(productRepository.findWithCategoryById(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getProductByIdForAdmin(productId))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

            verify(productRepository, times(1)).findWithCategoryById(productId);
            verifyNoInteractions(productImageRepository);
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(productMapper);
        }
    }

    @Nested
    @DisplayName("updateProduct()")
    class UpdateProductTests {

        @Test
        @DisplayName("Should update product details, replace all images, and return updated response")
        void shouldUpdateProductSuccessfully() {
            UUID productId = UUID.randomUUID();
            UUID newCategoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category oldCategory = Category.builder().id(UUID.randomUUID()).name("Old Cat").build();
            Category newCategory = Category.builder().id(newCategoryId).name("New Cat").build();

            Product existingProduct = Product.builder()
                    .id(productId)
                    .name("Old Name")
                    .description("Old Desc")
                    .price(new BigDecimal("1000"))
                    .stock(5)
                    .category(oldCategory)
                    .thumbnailKey("products/old-thumb.png")
                    .active(false)
                    .build();

            AdminProductRequest request = new AdminProductRequest(
                    "Updated Name",
                    "Updated Desc",
                    new BigDecimal("3000000"),
                    100,
                    newCategoryId.toString(),
                    List.of("products/new-img-1.png", "products/new-img-2.png"),
                    true
            );

            List<ProductImage> savedNewImages = List.of(
                    ProductImage.builder().id(UUID.randomUUID()).product(existingProduct).imageKey("products/new-img-1.png").position(0).build(),
                    ProductImage.builder().id(UUID.randomUUID()).product(existingProduct).imageKey("products/new-img-2.png").position(1).build()
            );

            List<ProductImageResponse> imageResponses = List.of(
                    new ProductImageResponse("products/new-img-1.png", "https://cdn.example.com/new-img-1.png"),
                    new ProductImageResponse("products/new-img-2.png", "https://cdn.example.com/new-img-2.png")
            );

            AdminProductDetailResponse expectedResponse = new AdminProductDetailResponse(
                    productId,
                    "Updated Name",
                    "Updated Desc",
                    new CategoryBriefResponse(newCategoryId, "New Cat"),
                    new BigDecimal("3000000"),
                    100,
                    imageResponses,
                    true,
                    BigDecimal.ZERO,
                    0,
                    now,
                    now
            );

            when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
            when(categoryService.getEntityById(newCategoryId)).thenReturn(newCategory);
            when(productImageRepository.saveAll(anyList())).thenReturn(savedNewImages);
            when(objectStorageService.getPublicUrl("products/new-img-1.png")).thenReturn("https://cdn.example.com/new-img-1.png");
            when(objectStorageService.getPublicUrl("products/new-img-2.png")).thenReturn("https://cdn.example.com/new-img-2.png");
            when(productMapper.toAdminDetailResponse(existingProduct, imageResponses)).thenReturn(expectedResponse);

            AdminProductDetailResponse actualResponse = productService.updateProduct(productId, request);

            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.id()).isEqualTo(productId);
            assertThat(actualResponse.name()).isEqualTo("Updated Name");
            assertThat(actualResponse.images()).hasSize(2);

            verify(productRepository).findById(productId);
            verify(categoryService).getEntityById(newCategoryId);
            verify(productMapper).updateEntityFromRequest(request, existingProduct);
            assertThat(existingProduct.getCategory()).isEqualTo(newCategory);
            assertThat(existingProduct.getThumbnailKey()).isEqualTo("products/new-img-1.png");

            verify(productImageRepository).deleteAllByProductId(productId);
            verify(productImageRepository).saveAll(anyList());
            verify(productMapper).toAdminDetailResponse(existingProduct, imageResponses);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when updating non-existent product")
        void shouldThrowWhenProductNotFound() {
            UUID productId = UUID.randomUUID();
            AdminProductRequest request = new AdminProductRequest(
                    "Name", "Desc", BigDecimal.TEN, 5,
                    UUID.randomUUID().toString(),
                    List.of("products/img.png"), true
            );

            when(productRepository.findById(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.updateProduct(productId, request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

            verify(productRepository).findById(productId);
            verifyNoInteractions(categoryService);
            verify(productImageRepository, never()).deleteAllByProductId(any());
            verify(productImageRepository, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when new category does not exist in database")
        void shouldThrowWhenCategoryNotFoundInDatabase() {
            UUID productId = UUID.randomUUID();
            UUID categoryId = UUID.randomUUID();
            Product existingProduct = Product.builder().id(productId).build();

            AdminProductRequest request = new AdminProductRequest(
                    "Name", "Desc", BigDecimal.TEN, 5,
                    categoryId.toString(),
                    List.of("products/img.png"), true
            );

            when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
            when(categoryService.getEntityById(categoryId))
                    .thenThrow(new AppException(ErrorCode.CATEGORY_NOT_FOUND));

            assertThatThrownBy(() -> productService.updateProduct(productId, request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(productRepository).findById(productId);
            verify(categoryService).getEntityById(categoryId);
            verify(productImageRepository, never()).deleteAllByProductId(any());
            verify(productImageRepository, never()).saveAll(any());
        }
    }

    @Nested
    @DisplayName("updateProductStatus()")
    class UpdateProductStatusTests {

        @Test
        @DisplayName("Should update status on managed entity when product exists")
        void shouldUpdateStatusSuccessfullyWhenProductExists() {
            UUID productId = UUID.randomUUID();
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category category = Category.builder()
                    .id(categoryId)
                    .name("Electronics")
                    .build();

            Product existingProduct = Product.builder()
                    .id(productId)
                    .name("Headphone")
                    .description("Desc")
                    .price(new BigDecimal("2500000"))
                    .stock(50)
                    .category(category)
                    .thumbnailKey("products/img-1.png")
                    .active(true)
                    .build();

            ProductImage image = ProductImage.builder()
                    .id(UUID.randomUUID())
                    .product(existingProduct)
                    .imageKey("products/img-1.png")
                    .position(0)
                    .build();

            List<ProductImageResponse> imageResponses = List.of(
                    new ProductImageResponse("products/img-1.png", "https://cdn.example.com/img-1.png")
            );

            AdminProductDetailResponse expectedResponse = new AdminProductDetailResponse(
                    productId,
                    "Headphone",
                    "Desc",
                    new CategoryBriefResponse(categoryId, "Electronics"),
                    new BigDecimal("2500000"),
                    50,
                    imageResponses,
                    false,
                    BigDecimal.ZERO,
                    0,
                    now,
                    now
            );

            when(productRepository.findWithCategoryById(productId)).thenReturn(Optional.of(existingProduct));
            when(productImageRepository.findAllByProductIdOrderByPositionAsc(productId)).thenReturn(List.of(image));
            when(objectStorageService.getPublicUrl("products/img-1.png")).thenReturn("https://cdn.example.com/img-1.png");
            when(productMapper.toAdminDetailResponse(existingProduct, imageResponses)).thenReturn(expectedResponse);

            AdminProductDetailResponse actualResponse = productService.updateProductStatus(productId, false);

            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.id()).isEqualTo(productId);
            assertThat(actualResponse.isActive()).isFalse();
            assertThat(existingProduct.isActive()).isFalse();

            verify(productRepository, times(1)).findWithCategoryById(productId);
            verify(productRepository, never()).save(any());
            verify(productImageRepository, times(1)).findAllByProductIdOrderByPositionAsc(productId);
            verify(productMapper, times(1)).toAdminDetailResponse(existingProduct, imageResponses);
        }

        @Test
        @DisplayName("Should be idempotent and not call save when status is unchanged")
        void shouldBeIdempotentWhenStatusIsUnchanged() {
            UUID productId = UUID.randomUUID();
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category category = Category.builder()
                    .id(categoryId)
                    .name("Electronics")
                    .build();

            Product existingProduct = Product.builder()
                    .id(productId)
                    .name("Headphone")
                    .description("Desc")
                    .price(new BigDecimal("2500000"))
                    .stock(50)
                    .category(category)
                    .thumbnailKey("products/img-1.png")
                    .active(false)
                    .build();

            ProductImage image = ProductImage.builder()
                    .id(UUID.randomUUID())
                    .product(existingProduct)
                    .imageKey("products/img-1.png")
                    .position(0)
                    .build();

            List<ProductImageResponse> imageResponses = List.of(
                    new ProductImageResponse("products/img-1.png", "https://cdn.example.com/img-1.png")
            );

            AdminProductDetailResponse expectedResponse = new AdminProductDetailResponse(
                    productId,
                    "Headphone",
                    "Desc",
                    new CategoryBriefResponse(categoryId, "Electronics"),
                    new BigDecimal("2500000"),
                    50,
                    imageResponses,
                    false,
                    BigDecimal.ZERO,
                    0,
                    now,
                    now
            );

            when(productRepository.findWithCategoryById(productId)).thenReturn(Optional.of(existingProduct));
            when(productImageRepository.findAllByProductIdOrderByPositionAsc(productId)).thenReturn(List.of(image));
            when(objectStorageService.getPublicUrl("products/img-1.png")).thenReturn("https://cdn.example.com/img-1.png");
            when(productMapper.toAdminDetailResponse(existingProduct, imageResponses)).thenReturn(expectedResponse);

            AdminProductDetailResponse actualResponse = productService.updateProductStatus(productId, false);

            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.isActive()).isFalse();

            verify(productRepository, times(1)).findWithCategoryById(productId);
            verify(productRepository, never()).save(any());
            verify(productImageRepository, times(1)).findAllByProductIdOrderByPositionAsc(productId);
            verify(productMapper, times(1)).toAdminDetailResponse(existingProduct, imageResponses);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when product does not exist")
        void shouldThrowWhenProductNotFound() {
            UUID productId = UUID.randomUUID();

            when(productRepository.findWithCategoryById(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.updateProductStatus(productId, true))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

            verify(productRepository, times(1)).findWithCategoryById(productId);
            verify(productRepository, never()).save(any());
            verifyNoInteractions(productImageRepository);
            verifyNoInteractions(productMapper);
        }
    }

    @Nested
    @DisplayName("deductStock")
    class DeductStockTests {

        @Test
        @DisplayName("Should successfully deduct stock when stock is sufficient")
        void deductStock_WhenSufficientStock_ShouldSucceed() {
            UUID productId = UUID.randomUUID();
            int quantity = 2;

            when(productRepository.deductStock(productId, quantity)).thenReturn(1);

            productService.deductStock(productId, quantity);

            verify(productRepository, times(1)).deductStock(productId, quantity);
        }

        @Test
        @DisplayName("Should throw INSUFFICIENT_STOCK when deductStock returns 0")
        void deductStock_WhenInsufficientStock_ShouldThrowAppException() {
            UUID productId = UUID.randomUUID();
            int quantity = 5;

            when(productRepository.deductStock(productId, quantity)).thenReturn(0);

            assertThatThrownBy(() -> productService.deductStock(productId, quantity))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.INSUFFICIENT_STOCK));

            verify(productRepository, times(1)).deductStock(productId, quantity);
        }
    }

    @Nested
    @DisplayName("restoreStock")
    class RestoreStockTests {

        @Test
        @DisplayName("Should successfully restore stock")
        void restoreStock_WhenProductExists_ShouldSucceed() {
            UUID productId = UUID.randomUUID();
            int quantity = 2;

            when(productRepository.restoreStock(productId, quantity)).thenReturn(1);

            productService.restoreStock(productId, quantity);

            verify(productRepository, times(1)).restoreStock(productId, quantity);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when restoreStock returns 0")
        void restoreStock_WhenProductNotFound_ShouldThrowAppException() {
            UUID productId = UUID.randomUUID();
            int quantity = 5;

            when(productRepository.restoreStock(productId, quantity)).thenReturn(0);

            assertThatThrownBy(() -> productService.restoreStock(productId, quantity))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));

            verify(productRepository, times(1)).restoreStock(productId, quantity);
        }
    }
}
