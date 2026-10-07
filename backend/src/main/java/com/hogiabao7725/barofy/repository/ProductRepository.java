package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @EntityGraph(attributePaths = {"category"})
    List<Product> findAllByOrderByUpdatedAtDesc();

    @EntityGraph(attributePaths = {"category"})
    List<Product> findAllByActiveTrueAndCategoryActiveTrueOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findWithCategoryById(UUID id);

    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findByIdAndActiveTrueAndCategoryActiveTrue(UUID id);
}
