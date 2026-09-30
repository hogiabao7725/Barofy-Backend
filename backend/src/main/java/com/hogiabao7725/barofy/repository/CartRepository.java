package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {

    // Internals
    boolean existsByUserId(UUID userId);

    Optional<Cart> findByUserId(UUID userId);
}
