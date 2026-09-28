package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    @EntityGraph(attributePaths = {"images"})
    Optional<Product> findById(UUID id);

    List<Product> findAllByOrderByCreatedAtDesc();
}
