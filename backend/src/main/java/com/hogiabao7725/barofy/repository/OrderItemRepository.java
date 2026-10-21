package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrderIdOrderByIdAsc(UUID orderId);

    boolean existsByOrderIdAndProductId(UUID orderId, UUID productId);
}

