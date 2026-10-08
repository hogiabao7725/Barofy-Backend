package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    Optional<CartItem> findByCartIdAndProductId(UUID cartId, UUID productId);

    @EntityGraph(attributePaths = {"product"})
    Optional<CartItem> findWithProductByCartIdAndProductId(UUID cartId, UUID productId);

    @Query("SELECT ci FROM CartItem ci " +
           "JOIN FETCH ci.product p " +
           "JOIN FETCH p.category c " +
           "WHERE ci.cart.id = :cartId " +
           "ORDER BY ci.createdAt DESC")
    List<CartItem> findAllByCartIdWithProduct(@Param("cartId") UUID cartId);

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.id = :cartId")
    void deleteAllByCartId(@Param("cartId") UUID cartId);
}
