package com.hogiabao7725.barofy.repository.specification;

import com.hogiabao7725.barofy.dto.product.request.ProductFilterRequest;
import com.hogiabao7725.barofy.entity.Product;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

public final class ProductSpecifications {

    private static final String FIELD_ID = "id";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_DESCRIPTION = "description";
    private static final String FIELD_PRICE = "price";
    private static final String FIELD_ACTIVE = "active";
    private static final String FIELD_CATEGORY = "category";

    private ProductSpecifications() {

    }

    public static Specification<Product> build(ProductFilterRequest request) {
        if (request == null) {
            return isAvailable();
        }

        return Specification.where(isAvailable())
                .and(search(request.search()))
                .and(hasCategory(request.categoryId()))
                .and(priceBetween(request.minPrice(), request.maxPrice()));
    }

    public static Specification<Product> isAvailable() {
        return (root, query, cb) -> cb.and(
                cb.isTrue(root.get(FIELD_ACTIVE)),
                cb.isTrue(root.get(FIELD_CATEGORY).get(FIELD_ACTIVE))
        );
    }

    public static Specification<Product> search(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }

        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get(FIELD_NAME)), pattern),
                cb.like(cb.lower(root.get(FIELD_CATEGORY).get(FIELD_NAME)), pattern),
                cb.like(cb.lower(root.get(FIELD_DESCRIPTION)), pattern)
        );
    }

    public static Specification<Product> hasCategory(UUID categoryId) {
        if (categoryId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get(FIELD_CATEGORY).get(FIELD_ID), categoryId);
    }

    public static Specification<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        BigDecimal min = sanitizePrice(minPrice);
        BigDecimal max = sanitizePrice(maxPrice);

        if (min != null && max != null) {
            BigDecimal lower = min.min(max);
            BigDecimal upper = min.max(max);
            return (root, query, cb) -> cb.between(root.get(FIELD_PRICE), lower, upper);
        }
        if (min != null) {
            return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get(FIELD_PRICE), min);
        }
        if (max != null) {
            return (root, query, cb) -> cb.lessThanOrEqualTo(root.get(FIELD_PRICE), max);
        }

        return Specification.unrestricted();
    }

    private static BigDecimal sanitizePrice(BigDecimal price) {
        return (price != null && price.compareTo(BigDecimal.ZERO) > 0) ? price : null;
    }
}
