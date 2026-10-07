package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductImageResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductSummaryResponse;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface ProductMapper {

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "active", source = "isActive")
    Product toEntity(AdminProductRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "thumbnailKey", ignore = true)
    @Mapping(target = "active", source = "isActive")
    void updateEntityFromRequest(AdminProductRequest request, @MappingTarget Product product);

    @Mapping(target = "images", source = "images")
    @Mapping(target = "isActive", source = "product.active")
    AdminProductDetailResponse toAdminDetailResponse(
            Product product,
            List<ProductImageResponse> images
    );

    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "category", source = "product.category")
    @Mapping(target = "isActive", source = "product.active")
    AdminProductSummaryResponse toAdminSummaryResponse(Product product, String imageUrl);

    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "category", source = "product.category")
    ProductSummaryResponse toSummaryResponse(Product product, String imageUrl);

    @Mapping(target = "imageUrls", source = "imageUrls")
    @Mapping(target = "category", source = "product.category")
    ProductDetailResponse toDetailResponse(Product product, List<String> imageUrls);
}
