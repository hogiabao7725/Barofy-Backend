package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.common.PageResponse;
import com.hogiabao7725.barofy.dto.common.PaginationRequest;
import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.request.ProductFilterRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductImageResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.ProductImage;
import com.hogiabao7725.barofy.event.ProductUpdatedEvent;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.ProductMapper;
import com.hogiabao7725.barofy.repository.ProductImageRepository;
import com.hogiabao7725.barofy.repository.ProductRepository;
import com.hogiabao7725.barofy.repository.specification.ProductSpecifications;
import com.hogiabao7725.barofy.service.CategoryService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_AVERAGE_RATING = "averageRating";
    private static final String FIELD_TOTAL_REVIEWS = "totalReviews";
    private static final String FIELD_PRICE = "price";

    private static final String SORT_PRICE_ASC = "price_asc";
    private static final String SORT_PRICE_DESC = "price_desc";
    private static final String SORT_RATING = "rating";

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, FIELD_CREATED_AT);

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductMapper productMapper;
    private final CategoryService categoryService;
    private final ObjectStorageService objectStorageService;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public AdminProductDetailResponse createProduct(AdminProductRequest request) {
        Category category = categoryService.getEntityById(request.categoryId());

        String thumbnailKey = request.imageKeys().getFirst();

        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        product.setThumbnailKey(thumbnailKey);
        Product savedProduct = productRepository.save(product);

        List<ProductImage> productImages = buildProductImages(savedProduct, request.imageKeys());
        List<ProductImage> savedImages = productImageRepository.saveAll(productImages);

        List<ProductImageResponse> imageResponses = toImageResponses(savedImages);

        // Publish Event
        eventPublisher.publishEvent(new ProductUpdatedEvent(
                savedProduct.getId(),
                ProductUpdatedEvent.Action.CREATED
        ));

        return productMapper.toAdminDetailResponse(savedProduct, imageResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminProductSummaryResponse> getAllProductsForAdmin() {
        return productRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(product -> productMapper.toAdminSummaryResponse(
                        product,
                        objectStorageService.getPublicUrl(product.getThumbnailKey())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> getActiveProducts(
            ProductFilterRequest request,
            PaginationRequest pagination
    ) {
        Specification<Product> spec = ProductSpecifications.build(request);
        Pageable pageable = pagination.toPageable(resolveSort(pagination.sort()));

        Page<ProductSummaryResponse> responsePage = productRepository.findAll(spec, pageable)
                .map(product -> productMapper.toSummaryResponse(
                        product,
                        objectStorageService.getPublicUrl(product.getThumbnailKey())
                ));

        return PageResponse.from(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getActiveProductById(UUID id) {
        Product product = productRepository.findByIdAndActiveTrueAndCategoryActiveTrue(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        List<ProductImage> images = productImageRepository.findAllByProductIdOrderByPositionAsc(id);
        List<String> imageUrls = images.stream()
                .map(img -> objectStorageService.getPublicUrl(img.getImageKey()))
                .toList();

        return productMapper.toDetailResponse(product, imageUrls);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminProductDetailResponse getProductByIdForAdmin(UUID id) {
        Product product = productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        List<ProductImage> images = productImageRepository.findAllByProductIdOrderByPositionAsc(id);
        List<ProductImageResponse> imageResponses = toImageResponses(images);

        return productMapper.toAdminDetailResponse(product, imageResponses);
    }

    @Override
    @Transactional
    public AdminProductDetailResponse updateProduct(UUID id, AdminProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        Category category = categoryService.getEntityById(request.categoryId());

        String thumbnailKey = request.imageKeys().getFirst();

        productMapper.updateEntityFromRequest(request, product);
        product.setCategory(category);
        product.setThumbnailKey(thumbnailKey);

        productImageRepository.deleteAllByProductId(id);

        List<ProductImage> productImages = buildProductImages(product, request.imageKeys());
        List<ProductImage> savedImages = productImageRepository.saveAll(productImages);

        List<ProductImageResponse> imageResponses = toImageResponses(savedImages);

        // Publish Event
        eventPublisher.publishEvent(new ProductUpdatedEvent(
                product.getId(),
                ProductUpdatedEvent.Action.UPDATED
        ));

        return productMapper.toAdminDetailResponse(product, imageResponses);
    }

    @Override
    @Transactional
    public AdminProductSummaryResponse updateProductStatus(UUID id, boolean isActive) {
        Product product = productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        product.setActive(isActive);

        String imageUrl = objectStorageService.getPublicUrl(product.getThumbnailKey());
        return productMapper.toAdminSummaryResponse(product, imageUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getActiveEntityById(UUID id) {
        return productRepository.findByIdAndActiveTrueAndCategoryActiveTrue(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public Product getEntityById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Override
    @Transactional
    public void deductStock(UUID productId, int quantity) {
        int updatedRows = productRepository.deductStock(productId, quantity);
        if (updatedRows < 1) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }
    }

    @Override
    @Transactional
    public void restoreStock(UUID productId, int quantity) {
        int updatedRows = productRepository.restoreStock(productId, quantity);
        if (updatedRows < 1) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void updateRatingSummary(UUID productId, Integer totalReviews, BigDecimal averageRating) {
        productRepository.updateRatingSummary(productId, totalReviews, averageRating);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> getEntityWithCategoryById(UUID id) {
        return productRepository.findWithCategoryById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getEntitiesWithCategoryByIds(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return productRepository.findAllWithCategoryByIdIn(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllEntitiesForIndexing() {
        return productRepository.findAll(
                Specification.unrestricted(),
                Sort.by("id").ascending()
        );
    }

    private List<ProductImage> buildProductImages(Product product, List<String> imageKeys) {
        List<ProductImage> images = new ArrayList<>(imageKeys.size());
        for (int i = 0; i < imageKeys.size(); i++) {
            images.add(ProductImage.builder()
                    .product(product)
                    .imageKey(imageKeys.get(i))
                    .position(i)
                    .build());
        }
        return images;
    }

    private List<ProductImageResponse> toImageResponses(List<ProductImage> images) {
        return images.stream()
                .map(img -> new ProductImageResponse(
                        img.getImageKey(),
                        objectStorageService.getPublicUrl(img.getImageKey())
                ))
                .toList();
    }

    private Sort resolveSort(String sortParam) {
        if (!StringUtils.hasText(sortParam)) {
            return DEFAULT_SORT;
        }

        return switch (sortParam.trim().toLowerCase(Locale.ROOT)) {
            case SORT_PRICE_ASC -> Sort.by(Sort.Direction.ASC, FIELD_PRICE).and(DEFAULT_SORT);
            case SORT_PRICE_DESC -> Sort.by(Sort.Direction.DESC, FIELD_PRICE).and(DEFAULT_SORT);
            case SORT_RATING -> Sort.by(Sort.Direction.DESC, FIELD_AVERAGE_RATING)
                    .and(Sort.by(Sort.Direction.DESC, FIELD_TOTAL_REVIEWS))
                    .and(DEFAULT_SORT);
            default -> DEFAULT_SORT;
        };
    }
}
