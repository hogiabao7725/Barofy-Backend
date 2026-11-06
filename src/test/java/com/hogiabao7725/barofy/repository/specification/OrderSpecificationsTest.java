package com.hogiabao7725.barofy.repository.specification;

import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.enums.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OrderSpecifications Unit Tests")
class OrderSpecificationsTest {

    @Nested
    @DisplayName("hasUserId()")
    class HasUserIdTests {

        @Test
        @DisplayName("Should return unrestricted specification when userId is null")
        void shouldReturnUnrestricted_whenUserIdIsNull() {
            Specification<Order> spec = OrderSpecifications.hasUserId(null);

            assertThat(spec).isNotNull();
            assertThat(spec.toPredicate(null, null, null)).isNull();
        }

        @Test
        @DisplayName("Should return valid specification when userId is provided")
        void shouldReturnValidSpec_whenUserIdIsProvided() {
            Specification<Order> spec = OrderSpecifications.hasUserId(UUID.randomUUID());

            assertThat(spec).isNotNull();
        }
    }

    @Nested
    @DisplayName("hasStatus()")
    class HasStatusTests {

        @Test
        @DisplayName("Should return unrestricted specification when status is null")
        void shouldReturnUnrestricted_whenStatusIsNull() {
            Specification<Order> spec = OrderSpecifications.hasStatus(null);

            assertThat(spec).isNotNull();
            assertThat(spec.toPredicate(null, null, null)).isNull();
        }

        @Test
        @DisplayName("Should return valid specification when status is provided")
        void shouldReturnValidSpec_whenStatusIsProvided() {
            Specification<Order> spec = OrderSpecifications.hasStatus(OrderStatus.CONFIRMED);

            assertThat(spec).isNotNull();
        }
    }

    @Nested
    @DisplayName("byCustomer()")
    class ByCustomerTests {

        @Test
        @DisplayName("Should return specification when request is null")
        void shouldReturnSpec_whenRequestIsNull() {
            Specification<Order> spec = OrderSpecifications.byCustomer(UUID.randomUUID(), null);

            assertThat(spec).isNotNull();
        }

        @Test
        @DisplayName("Should return specification when status is specified in request")
        void shouldReturnSpec_whenStatusIsSpecifiedInRequest() {
            OrderFilterRequest request = new OrderFilterRequest(OrderStatus.PENDING, "updated_at_desc");
            Specification<Order> spec = OrderSpecifications.byCustomer(UUID.randomUUID(), request);

            assertThat(spec).isNotNull();
        }
    }
}
