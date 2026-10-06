package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @Query("""
            SELECT p
            FROM Product p
            JOIN FETCH p.category
            ORDER BY p.updatedAt DESC
            """)
    List<Product> findAllWithCategoryForAdmin();
}
