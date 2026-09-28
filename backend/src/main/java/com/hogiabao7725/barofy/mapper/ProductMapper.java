package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.request.ProductCreateRequest;
import com.hogiabao7725.barofy.dto.request.ProductUpdateRequest;
import com.hogiabao7725.barofy.dto.response.ProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "totalReviews", ignore = true)
    Product toProduct(ProductCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "totalReviews", ignore = true)
    void updateProduct(ProductUpdateRequest request, @MappingTarget Product product);

    @Mapping(target = "id", expression = "java(product.getId() != null ? product.getId().toString() : null)")
    @Mapping(target = "images", source = "imageUrls")
    ProductResponse toProductResponse(Product product, List<String> imageUrls);
}
