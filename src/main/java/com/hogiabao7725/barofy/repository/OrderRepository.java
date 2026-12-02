package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.dto.order.model.OrderStatusCount;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByIdAndUserId(UUID id, UUID userId);

    Optional<Order> findByPaymentIntentId(String paymentIntentId);

    @Query("SELECT o.id FROM Order o WHERE o.status = :status AND o.createdAt < :cutoffTime")
    List<UUID> findExpiredOrderIds(@Param("status") OrderStatus status, @Param("cutoffTime") Instant cutoffTime);

    @Query("""
        SELECT
            o.status AS status,
            COUNT(o) AS count
        FROM Order o
        WHERE o.user.id = :userId
        GROUP BY o.status
    """)
    List<OrderStatusCount> countOrdersByStatus(@Param("userId") UUID userId);

    // For AI
    List<Order> findAllByOrderNumberInAndUserId(Collection<String> orderNumbers, UUID userId);

    Optional<Order> findByOrderNumberIgnoreCaseAndUserId(String orderNumber, UUID userId);
}

