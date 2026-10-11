package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
}
