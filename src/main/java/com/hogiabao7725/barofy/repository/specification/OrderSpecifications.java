package com.hogiabao7725.barofy.repository.specification;

import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.enums.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class OrderSpecifications {

    private static final String FIELD_USER = "user";
    private static final String FIELD_ID = "id";
    private static final String FIELD_STATUS = "status";

    private OrderSpecifications() {

    }

    public static Specification<Order> byCustomer(UUID userId, OrderFilterRequest request) {
        if (request == null) {
            return hasUserId(userId);
        }
        return Specification.where(hasUserId(userId))
                .and(hasStatus(request.status()));
    }

    public static Specification<Order> hasUserId(UUID userId) {
        if (userId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get(FIELD_USER).get(FIELD_ID), userId);
    }

    public static Specification<Order> hasStatus(OrderStatus status) {
        if (status == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get(FIELD_STATUS), status);
    }
}
