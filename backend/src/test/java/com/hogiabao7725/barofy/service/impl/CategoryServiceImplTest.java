package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.mapper.CategoryMapper;
import com.hogiabao7725.barofy.repository.CategoryRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryServiceImpl Unit Tests")
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ObjectStorageService objectStorageService;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Nested
    @DisplayName("getActiveCategories()")
    class GetActiveCategoriesTests {

        @Test
        @DisplayName("Should return mapped list of active categories sorted by name")
        void shouldReturnMappedListOfActiveCategories() {
            UUID id1 = UUID.randomUUID();
            UUID id2 = UUID.randomUUID();

            Category cat1 = Category.builder()
                    .id(id1)
                    .name("Books")
                    .imageKey("categories/books.png")
                    .description("Reading books")
                    .isActive(true)
                    .build();

            Category cat2 = Category.builder()
                    .id(id2)
                    .name("Electronics")
                    .imageKey("categories/electronics.png")
                    .description("Gadgets and computers")
                    .isActive(true)
                    .build();

            List<Category> categories = List.of(cat1, cat2);

            when(categoryRepository.findAllByIsActiveTrueOrderByNameAsc()).thenReturn(categories);
            when(objectStorageService.getPublicUrl("categories/books.png")).thenReturn("https://cdn.example.com/books.png");
            when(objectStorageService.getPublicUrl("categories/electronics.png")).thenReturn("https://cdn.example.com/electronics.png");

            when(categoryMapper.toSummaryResponse(cat1, "https://cdn.example.com/books.png"))
                    .thenReturn(new CategorySummaryResponse(id1, "Books", "https://cdn.example.com/books.png", "Reading books"));
            when(categoryMapper.toSummaryResponse(cat2, "https://cdn.example.com/electronics.png"))
                    .thenReturn(new CategorySummaryResponse(id2, "Electronics", "https://cdn.example.com/electronics.png", "Gadgets and computers"));

            List<CategorySummaryResponse> result = categoryService.getActiveCategories();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).name()).isEqualTo("Books");
            assertThat(result.get(0).imageUrl()).isEqualTo("https://cdn.example.com/books.png");
            assertThat(result.get(1).name()).isEqualTo("Electronics");
            assertThat(result.get(1).imageUrl()).isEqualTo("https://cdn.example.com/electronics.png");

            verify(categoryRepository, times(1)).findAllByIsActiveTrueOrderByNameAsc();
            verify(objectStorageService, times(1)).getPublicUrl("categories/books.png");
            verify(objectStorageService, times(1)).getPublicUrl("categories/electronics.png");
            verify(categoryMapper, times(1)).toSummaryResponse(cat1, "https://cdn.example.com/books.png");
            verify(categoryMapper, times(1)).toSummaryResponse(cat2, "https://cdn.example.com/electronics.png");
        }

        @Test
        @DisplayName("Should return empty list when no active categories exist")
        void shouldReturnEmptyListWhenNoCategoriesExist() {
            when(categoryRepository.findAllByIsActiveTrueOrderByNameAsc()).thenReturn(Collections.emptyList());

            List<CategorySummaryResponse> result = categoryService.getActiveCategories();

            assertThat(result).isEmpty();
            verify(categoryRepository, times(1)).findAllByIsActiveTrueOrderByNameAsc();
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(categoryMapper);
        }
    }
}
