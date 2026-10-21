package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.dto.review.model.RatingSummary;
import com.hogiabao7725.barofy.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    boolean existsByUserIdAndOrderIdAndProductId(UUID userId, UUID orderId, UUID productId);

    @EntityGraph(attributePaths = {"product"})
    Optional<Review> findByIdAndUserId(UUID id, UUID userId);

    @EntityGraph(attributePaths = {"product"})
    List<Review> findAllByOrderIdAndUserIdOrderByCreatedAtAsc(UUID orderId, UUID userId);

    @EntityGraph(attributePaths = {"user"})
    List<Review> findAllByProductIdOrderByCreatedAtDesc(UUID productId);

    @Query("""
        SELECT
            COUNT(r) AS totalReviews,
            COALESCE(AVG(CAST(r.rating AS double)), 0.0) AS averageRating
        FROM Review r
        WHERE r.product.id = :productId
    """)
    RatingSummary calculateRatingSummary(@Param("productId") UUID productId);
}
