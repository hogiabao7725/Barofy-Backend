package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, UUID> {

    boolean existsByUserIdAndProductId(UUID userId, UUID productId);
}
