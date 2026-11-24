package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Product;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    @EntityGraph(attributePaths = {"category"})
    @NonNull
    Page<Product> findAll(@Nullable Specification<Product> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    @NonNull
    List<Product> findAll(@Nullable Specification<Product> spec, @NonNull Sort sort);

    @EntityGraph(attributePaths = {"category"})
    List<Product> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findWithCategoryById(UUID id);

    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findByIdAndActiveTrueAndCategoryActiveTrue(UUID id);

    @Modifying
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
    int deductStock(@Param("id") UUID id, @Param("quantity") int quantity);

    @Modifying
    @Query("UPDATE Product p SET p.stock = p.stock + :quantity WHERE p.id = :id")
    int restoreStock(@Param("id") UUID id, @Param("quantity") int quantity);

    @Modifying
    @Query("UPDATE Product p SET p.totalReviews = :totalReviews, p.averageRating = :averageRating WHERE p.id = :id")
    void updateRatingSummary(@Param("id") UUID id, @Param("totalReviews") Integer totalReviews, @Param("averageRating") BigDecimal averageRating);

    @EntityGraph(attributePaths = {"category"})
    List<Product> findAllWithCategoryByIdIn(Collection<UUID> ids);
}
