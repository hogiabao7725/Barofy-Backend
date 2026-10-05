package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.category.response.CategorySummaryResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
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
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    @Nested
    @DisplayName("getActiveCategoryById()")
    class GetActiveCategoryByIdTests {

        @Test
        @DisplayName("Should return category summary when active category exists")
        void shouldReturnCategoryWhenFoundAndActive() {
            UUID categoryId = UUID.randomUUID();
            Category category = Category.builder()
                    .id(categoryId)
                    .name("Fashion")
                    .imageKey("categories/fashion.png")
                    .description("Clothing and shoes")
                    .isActive(true)
                    .build();

            CategorySummaryResponse expectedResponse = new CategorySummaryResponse(
                    categoryId, "Fashion", "https://cdn.example.com/fashion.png", "Clothing and shoes"
            );

            when(categoryRepository.findByIdAndIsActiveTrue(categoryId)).thenReturn(Optional.of(category));
            when(objectStorageService.getPublicUrl("categories/fashion.png")).thenReturn("https://cdn.example.com/fashion.png");
            when(categoryMapper.toSummaryResponse(category, "https://cdn.example.com/fashion.png")).thenReturn(expectedResponse);

            CategorySummaryResponse result = categoryService.getActiveCategoryById(categoryId);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(categoryId);
            assertThat(result.name()).isEqualTo("Fashion");
            assertThat(result.imageUrl()).isEqualTo("https://cdn.example.com/fashion.png");

            verify(categoryRepository, times(1)).findByIdAndIsActiveTrue(categoryId);
            verify(objectStorageService, times(1)).getPublicUrl("categories/fashion.png");
            verify(categoryMapper, times(1)).toSummaryResponse(category, "https://cdn.example.com/fashion.png");
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when category does not exist or is inactive")
        void shouldThrowExceptionWhenNotFoundOrInactive() {
            UUID categoryId = UUID.randomUUID();
            when(categoryRepository.findByIdAndIsActiveTrue(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.getActiveCategoryById(categoryId))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryRepository, times(1)).findByIdAndIsActiveTrue(categoryId);
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(categoryMapper);
        }
    }
}
