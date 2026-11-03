package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.WishlistItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, UUID> {

    boolean existsByUserIdAndProductId(UUID userId, UUID productId);

    @EntityGraph(attributePaths = {"product", "product.category"})
    List<WishlistItem> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    @Modifying
    @Query("DELETE FROM WishlistItem wi WHERE wi.user.id = :userId AND wi.product.id = :productId")
    void deleteByUserIdAndProductId(@Param("userId") UUID userId, @Param("productId") UUID productId);

    @Modifying
    @Query("DELETE FROM WishlistItem wi WHERE wi.user.id = :userId AND wi.product.id IN :productIds")
    void deleteAllByUserIdAndProductIdIn(@Param("userId") UUID userId, @Param("productIds") List<UUID> productIds);

    @Modifying
    @Query("DELETE FROM WishlistItem wi WHERE wi.user.id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
