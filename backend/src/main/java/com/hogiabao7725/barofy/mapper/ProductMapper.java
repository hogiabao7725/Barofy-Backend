package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.product.request.AdminProductRequest;
import com.hogiabao7725.barofy.dto.product.response.AdminProductDetailResponse;
import com.hogiabao7725.barofy.dto.product.response.AdminProductSummaryResponse;
import com.hogiabao7725.barofy.dto.product.response.ProductImageResponse;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface ProductMapper {

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "active", source = "isActive")
    Product toEntity(AdminProductRequest request);

    @Mapping(target = "images", source = "images")
    @Mapping(target = "isActive", source = "product.active")
    AdminProductDetailResponse toAdminDetailResponse(
            Product product,
            List<ProductImageResponse> images
    );

    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "category", source = "product.category")
    @Mapping(target = "isActive", source = "product.active")
    AdminProductSummaryResponse toAdminSummaryResponse(
            Product product,
            String imageUrl
    );
}
