package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
}
