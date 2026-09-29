package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.request.ProductCreateRequest;
import com.hogiabao7725.barofy.dto.request.ProductUpdateRequest;
import com.hogiabao7725.barofy.dto.response.ProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.ProductMapper;
import com.hogiabao7725.barofy.repository.ProductRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.TransactionalFileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ObjectStorageService objectStorageService;

    @Mock
    private TransactionalFileService transactionalFileService;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, objectStorageService, transactionalFileService, productMapper);
    }

    @Test
    void createProduct_shouldSaveProductAndUploadImages_whenRequestIsValid() {
        // Arrange
        MockMultipartFile file1 = new MockMultipartFile("images", "img1.png", "image/png", new byte[]{1, 2, 3});
        MockMultipartFile file2 = new MockMultipartFile("images", "img2.png", "image/png", new byte[]{4, 5, 6});

        ProductCreateRequest request = new ProductCreateRequest(
                "Wireless Headphones",
                "Great sound quality",
                BigDecimal.valueOf(149.99),
                50,
                "Electronics",
                List.of(file1, file2)
        );

        UUID generatedId = UUID.randomUUID();
        Instant now = Instant.now();
        String key1 = "products/key1.png";
        String key2 = "products/key2.png";
        String url1 = "https://pub.r2.dev/products/key1.png";
        String url2 = "https://pub.r2.dev/products/key2.png";

        when(objectStorageService.upload(file1, "products")).thenReturn(key1);
        when(objectStorageService.upload(file2, "products")).thenReturn(key2);
        when(objectStorageService.getPublicUrl(key1)).thenReturn(url1);
        when(objectStorageService.getPublicUrl(key2)).thenReturn(url2);

        Product productToSave = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .category(request.category())
                .build();
        when(productMapper.toProduct(request)).thenReturn(productToSave);

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            saved.setId(generatedId);
            return saved;
        });

        ProductResponse expectedResponse = ProductResponse.builder()
                .id(generatedId.toString())
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .category(request.category())
                .images(List.of(url1, url2))
                .averageRating(BigDecimal.ZERO)
                .totalReviews(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        when(productMapper.toProductResponse(any(Product.class), eq(List.of(url1, url2)))).thenReturn(expectedResponse);

        // Act
        ProductResponse result = productService.create(request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(generatedId.toString());
        assertThat(result.name()).isEqualTo("Wireless Headphones");
        assertThat(result.images()).containsExactly(url1, url2);

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(productCaptor.capture());

        Product captured = productCaptor.getValue();
        assertThat(captured.getName()).isEqualTo("Wireless Headphones");
        assertThat(captured.getImages()).hasSize(2);
        assertThat(captured.getImages().get(0).getImageKey()).isEqualTo(key1);
        assertThat(captured.getImages().get(0).getPosition()).isEqualTo(0);
        assertThat(captured.getImages().get(0).getProduct()).isEqualTo(captured);
        assertThat(captured.getImages().get(1).getImageKey()).isEqualTo(key2);
        assertThat(captured.getImages().get(1).getPosition()).isEqualTo(1);
        assertThat(captured.getImages().get(1).getProduct()).isEqualTo(captured);

        verify(objectStorageService).upload(file1, "products");
        verify(objectStorageService).upload(file2, "products");
        verify(transactionalFileService).deleteAfterRollback(key1);
        verify(transactionalFileService).deleteAfterRollback(key2);
    }

    @Test
    void getById_shouldReturnProductResponse_whenProductExists() {
        // Arrange
        UUID productId = UUID.randomUUID();
        String key = "products/key.png";
        String url = "https://pub.r2.dev/products/key.png";
        Instant now = Instant.now();

        Product product = Product.builder()
                .id(productId)
                .name("Keyboard")
                .description("Mechanical keyboard")
                .price(BigDecimal.valueOf(99.99))
                .stock(20)
                .category("Electronics")
                .build();
        product.addImage(com.hogiabao7725.barofy.entity.ProductImage.builder()
                .imageKey(key)
                .position(0)
                .build());

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.of(product));
        when(objectStorageService.getPublicUrl(key)).thenReturn(url);

        ProductResponse expectedResponse = ProductResponse.builder()
                .id(productId.toString())
                .name("Keyboard")
                .description("Mechanical keyboard")
                .price(BigDecimal.valueOf(99.99))
                .stock(20)
                .category("Electronics")
                .images(List.of(url))
                .averageRating(BigDecimal.ZERO)
                .totalReviews(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        when(productMapper.toProductResponse(eq(product), eq(List.of(url)))).thenReturn(expectedResponse);

        // Act
        ProductResponse result = productService.getById(productId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(productId.toString());
        assertThat(result.name()).isEqualTo("Keyboard");
        assertThat(result.images()).containsExactly(url);
        verify(productRepository).findById(productId);
    }

    @Test
    void getById_shouldThrowAppException_whenProductNotFound() {
        // Arrange
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.getById(productId))
                .isInstanceOf(AppException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

        verify(productRepository).findById(productId);
        verifyNoInteractions(objectStorageService);
        verifyNoInteractions(productMapper);
    }

    @Test
    void getAll_shouldReturnListOfProductResponses_whenProductsExist() {
        // Arrange
        UUID productId = UUID.randomUUID();
        String key = "products/item.png";
        String url = "https://pub.r2.dev/products/item.png";
        Instant now = Instant.now();

        Product product = Product.builder()
                .id(productId)
                .name("Mouse")
                .description("Gaming mouse")
                .price(BigDecimal.valueOf(49.99))
                .stock(15)
                .category("Electronics")
                .build();
        product.addImage(com.hogiabao7725.barofy.entity.ProductImage.builder()
                .imageKey(key)
                .position(0)
                .build());

        when(productRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(product));
        when(objectStorageService.getPublicUrl(key)).thenReturn(url);

        ProductResponse expectedResponse = ProductResponse.builder()
                .id(productId.toString())
                .name("Mouse")
                .description("Gaming mouse")
                .price(BigDecimal.valueOf(49.99))
                .stock(15)
                .category("Electronics")
                .images(List.of(url))
                .averageRating(BigDecimal.ZERO)
                .totalReviews(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        when(productMapper.toProductResponse(eq(product), eq(List.of(url)))).thenReturn(expectedResponse);

        // Act
        List<ProductResponse> result = productService.getAll();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Mouse");
        assertThat(result.get(0).images()).containsExactly(url);
        verify(productRepository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void getAll_shouldReturnEmptyList_whenNoProductsExist() {
        // Arrange
        when(productRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

        // Act
        List<ProductResponse> result = productService.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(productRepository).findAllByOrderByCreatedAtDesc();
        verifyNoInteractions(objectStorageService);
        verifyNoInteractions(productMapper);
    }

    @Test
    void update_shouldUpdateFieldsAndKeepImages_whenImagesAreNull() {
        // Arrange
        UUID productId = UUID.randomUUID();
        String oldKey = "products/old-key.png";
        String oldUrl = "https://pub.r2.dev/products/old-key.png";
        Instant now = Instant.now();

        Product existingProduct = Product.builder()
                .id(productId)
                .name("Old Name")
                .description("Old Description")
                .price(BigDecimal.valueOf(50.0))
                .stock(10)
                .category("Old Category")
                .build();
        existingProduct.addImage(com.hogiabao7725.barofy.entity.ProductImage.builder()
                .imageKey(oldKey)
                .position(0)
                .build());

        ProductUpdateRequest request = new ProductUpdateRequest(
                "New Name",
                "New Description",
                BigDecimal.valueOf(75.0),
                25,
                "New Category",
                null
        );

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(objectStorageService.getPublicUrl(oldKey)).thenReturn(oldUrl);

        ProductResponse expectedResponse = ProductResponse.builder()
                .id(productId.toString())
                .name("New Name")
                .description("New Description")
                .price(BigDecimal.valueOf(75.0))
                .stock(25)
                .category("New Category")
                .images(List.of(oldUrl))
                .averageRating(BigDecimal.ZERO)
                .totalReviews(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        when(productMapper.toProductResponse(any(Product.class), eq(List.of(oldUrl)))).thenReturn(expectedResponse);

        // Act
        ProductResponse result = productService.update(productId, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("New Name");
        assertThat(result.price()).isEqualTo(BigDecimal.valueOf(75.0));
        assertThat(result.images()).containsExactly(oldUrl);

        verify(productRepository).findById(productId);
        verify(productMapper).updateProduct(request, existingProduct);
        verify(productRepository).save(existingProduct);
        verifyNoInteractions(transactionalFileService);
        verify(objectStorageService, never()).upload(any(), any());
    }

    @Test
    void update_shouldReplaceImagesAndDeleteOldImages_whenNewImagesProvided() {
        // Arrange
        UUID productId = UUID.randomUUID();
        String oldKey = "products/old-image.png";
        String newKey = "products/new-image.png";
        String newUrl = "https://pub.r2.dev/products/new-image.png";
        Instant now = Instant.now();

        Product existingProduct = Product.builder()
                .id(productId)
                .name("Old Name")
                .description("Old Description")
                .price(BigDecimal.valueOf(50.0))
                .stock(10)
                .category("Old Category")
                .build();
        existingProduct.addImage(com.hogiabao7725.barofy.entity.ProductImage.builder()
                .imageKey(oldKey)
                .position(0)
                .build());

        MockMultipartFile newFile = new MockMultipartFile("images", "new.png", "image/png", new byte[]{1, 2});
        ProductUpdateRequest request = new ProductUpdateRequest(
                "Updated Name",
                "Updated Description",
                BigDecimal.valueOf(100.0),
                30,
                "Updated Category",
                List.of(newFile)
        );

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.of(existingProduct));
        when(objectStorageService.upload(newFile, "products")).thenReturn(newKey);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(objectStorageService.getPublicUrl(newKey)).thenReturn(newUrl);

        ProductResponse expectedResponse = ProductResponse.builder()
                .id(productId.toString())
                .name("Updated Name")
                .description("Updated Description")
                .price(BigDecimal.valueOf(100.0))
                .stock(30)
                .category("Updated Category")
                .images(List.of(newUrl))
                .averageRating(BigDecimal.ZERO)
                .totalReviews(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        when(productMapper.toProductResponse(any(Product.class), eq(List.of(newUrl)))).thenReturn(expectedResponse);

        // Act
        ProductResponse result = productService.update(productId, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Updated Name");
        assertThat(result.images()).containsExactly(newUrl);

        verify(productRepository).findById(productId);
        verify(productMapper).updateProduct(request, existingProduct);
        verify(transactionalFileService).deleteAfterCommit(oldKey);
        verify(objectStorageService).upload(newFile, "products");
        verify(transactionalFileService).deleteAfterRollback(newKey);
        verify(productRepository).save(existingProduct);
    }

    @Test
    void update_shouldThrowAppException_whenProductNotFound() {
        // Arrange
        UUID productId = UUID.randomUUID();
        ProductUpdateRequest request = new ProductUpdateRequest(
                "Name",
                "Desc",
                BigDecimal.TEN,
                5,
                "Category",
                null
        );
        when(productRepository.findById(productId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.update(productId, request))
                .isInstanceOf(AppException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any());
    }

    @Test
    void delete_shouldDeleteProductAndRegisterImagesForDeletion_whenProductExists() {
        // Arrange
        UUID productId = UUID.randomUUID();
        String key1 = "products/key1.png";
        String key2 = "products/key2.png";

        Product product = Product.builder()
                .id(productId)
                .name("Product to Delete")
                .description("Description")
                .price(BigDecimal.TEN)
                .stock(5)
                .category("Category")
                .build();
        product.addImage(com.hogiabao7725.barofy.entity.ProductImage.builder()
                .imageKey(key1)
                .position(0)
                .build());
        product.addImage(com.hogiabao7725.barofy.entity.ProductImage.builder()
                .imageKey(key2)
                .position(1)
                .build());

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.of(product));

        // Act
        productService.delete(productId);

        // Assert
        verify(productRepository).findById(productId);
        verify(transactionalFileService).deleteAfterCommit(key1);
        verify(transactionalFileService).deleteAfterCommit(key2);
        verify(productRepository).delete(product);
    }

    @Test
    void delete_shouldThrowAppException_whenProductNotFound() {
        // Arrange
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.delete(productId))
                .isInstanceOf(AppException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);

        verify(productRepository).findById(productId);
        verify(productRepository, never()).delete(any());
        verifyNoInteractions(transactionalFileService);
    }
}
