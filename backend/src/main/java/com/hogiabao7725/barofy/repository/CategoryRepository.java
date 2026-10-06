package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findAllByIsActiveTrueOrderByNameAsc();

    Optional<Category> findByIdAndIsActiveTrue(UUID id);

    List<Category> findAllByOrderByUpdatedAtDesc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
}
