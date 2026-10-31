package com.hogiabao7725.barofy.repository.specification;

import com.hogiabao7725.barofy.dto.product.request.ProductFilterRequest;
import com.hogiabao7725.barofy.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductSpecifications Unit Tests")
class ProductSpecificationsTest {

    @Nested
    @DisplayName("isAvailable()")
    class IsAvailableTests {

        @Test
        @DisplayName("Should return non-null specification for availability condition")
        void shouldReturnNonNullSpecification() {
            Specification<Product> spec = ProductSpecifications.isAvailable();
            assertThat(spec).isNotNull();
        }
    }

    @Nested
    @DisplayName("search()")
    class SearchTests {

        @Test
        @DisplayName("Should return unrestricted specification when keyword is null or blank")
        void shouldHandleNullOrBlankKeyword() {
            Specification<Product> nullSpec = ProductSpecifications.search(null);
            Specification<Product> emptySpec = ProductSpecifications.search("");
            Specification<Product> blankSpec = ProductSpecifications.search("   ");

            assertThat(nullSpec).isNotNull();
            assertThat(nullSpec.toPredicate(null, null, null)).isNull();
            assertThat(emptySpec.toPredicate(null, null, null)).isNull();
            assertThat(blankSpec.toPredicate(null, null, null)).isNull();
        }

        @Test
        @DisplayName("Should return valid specification when keyword has text")
        void shouldReturnValidSpecWhenKeywordHasText() {
            Specification<Product> spec = ProductSpecifications.search("matcha");
            assertThat(spec).isNotNull();
        }
    }

    @Nested
    @DisplayName("hasCategory()")
    class HasCategoryTests {

        @Test
        @DisplayName("Should return unrestricted specification when categoryId is null")
        void shouldHandleNullCategoryId() {
            assertThat(ProductSpecifications.hasCategory(null).toPredicate(null, null, null)).isNull();
        }

        @Test
        @DisplayName("Should return valid specification when categoryId is valid UUID")
        void shouldReturnValidSpecWhenValidUuid() {
            UUID validUuid = UUID.randomUUID();
            Specification<Product> spec = ProductSpecifications.hasCategory(validUuid);
            assertThat(spec).isNotNull();
        }
    }

    @Nested
    @DisplayName("priceBetween()")
    class PriceBetweenTests {

        @Test
        @DisplayName("Should return unrestricted specification when both prices are null, zero or negative")
        void shouldHandleNullZeroOrNegativePrices() {
            assertThat(ProductSpecifications.priceBetween(null, null).toPredicate(null, null, null)).isNull();
            assertThat(ProductSpecifications.priceBetween(BigDecimal.ZERO, BigDecimal.ZERO).toPredicate(null, null, null)).isNull();
            assertThat(ProductSpecifications.priceBetween(BigDecimal.valueOf(-100), BigDecimal.valueOf(-50)).toPredicate(null, null, null)).isNull();
        }

        @Test
        @DisplayName("Should return valid specification for valid price ranges")
        void shouldReturnValidSpecForValidRange() {
            Specification<Product> both = ProductSpecifications.priceBetween(BigDecimal.valueOf(10000), BigDecimal.valueOf(50000));
            Specification<Product> minOnly = ProductSpecifications.priceBetween(BigDecimal.valueOf(10000), null);
            Specification<Product> maxOnly = ProductSpecifications.priceBetween(null, BigDecimal.valueOf(50000));
            Specification<Product> inverted = ProductSpecifications.priceBetween(BigDecimal.valueOf(50000), BigDecimal.valueOf(10000));

            assertThat(both).isNotNull();
            assertThat(minOnly).isNotNull();
            assertThat(maxOnly).isNotNull();
            assertThat(inverted).isNotNull();
        }
    }

    @Nested
    @DisplayName("build()")
    class BuildTests {

        @Test
        @DisplayName("Should return availability specification when request is null")
        void shouldReturnAvailabilityWhenRequestIsNull() {
            Specification<Product> spec = ProductSpecifications.build(null);
            assertThat(spec).isNotNull();
        }

        @Test
        @DisplayName("Should combine all conditions into a single specification")
        void shouldCombineAllConditions() {
            ProductFilterRequest request = new ProductFilterRequest(
                    "coffee",
                    UUID.randomUUID(),
                    BigDecimal.valueOf(15000),
                    BigDecimal.valueOf(45000),
                    "price_asc"
            );

            Specification<Product> spec = ProductSpecifications.build(request);
            assertThat(spec).isNotNull();
        }
    }
}
