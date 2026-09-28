package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.request.ProductCreateRequest;
import com.hogiabao7725.barofy.dto.response.ProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.ProductImage;
import com.hogiabao7725.barofy.mapper.ProductMapper;
import com.hogiabao7725.barofy.repository.ProductRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.TransactionalFileService;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private static final String PRODUCT_STORAGE_FOLDER = "products";

    private final ProductRepository productRepository;

    private final ObjectStorageService objectStorageService;
    private final TransactionalFileService transactionalFileService;

    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        Product product = productMapper.toProduct(request);

        List<MultipartFile> images = request.images();
        for (int i = 0; i < images.size(); i++) {
            MultipartFile file = images.get(i);
            String imageKey = objectStorageService.upload(file, PRODUCT_STORAGE_FOLDER);
            transactionalFileService.deleteAfterRollback(imageKey);

            product.addImage(ProductImage.builder()
                    .imageKey(imageKey)
                    .position(i)
                    .build());
        }

        Product savedProduct = productRepository.save(product);

        List<String> imageUrls = extractImageUrls(savedProduct);

        return productMapper.toProductResponse(savedProduct, imageUrls);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        List<String> imageUrls = extractImageUrls(product);
        return productMapper.toProductResponse(product, imageUrls);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        List<Product> productList = productRepository.findAllByOrderByCreatedAtDesc();

        return productList.stream()
                .map(product -> productMapper.toProductResponse(product, extractImageUrls(product)))
                .toList();
    }

    private List<String> extractImageUrls(Product product) {
        return product.getImages().stream()
                .map(img -> objectStorageService.getPublicUrl(img.getImageKey()))
                .toList();
    }
}
