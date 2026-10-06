package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.category.request.AdminCategoryRequest;
import com.hogiabao7725.barofy.dto.category.response.AdminCategoryDetailResponse;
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

import java.time.Instant;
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

    @Nested
    @DisplayName("getAllCategoriesForAdmin()")
    class GetAllCategoriesForAdminTests {

        @Test
        @DisplayName("Should return all categories (active and inactive) ordered by createdAt desc")
        void shouldReturnAllCategoriesForAdmin() {
            UUID id1 = UUID.randomUUID();
            UUID id2 = UUID.randomUUID();
            Instant now = Instant.now();

            Category cat1 = Category.builder()
                    .id(id1)
                    .name("Fashion")
                    .imageKey("categories/fashion.png")
                    .description("Clothing and shoes")
                    .isActive(true)
                    .build();

            Category cat2 = Category.builder()
                    .id(id2)
                    .name("Old Category")
                    .imageKey(null)
                    .description("Archived")
                    .isActive(false)
                    .build();

            AdminCategoryDetailResponse response1 = new AdminCategoryDetailResponse(
                    id1, "Fashion", "https://cdn.example.com/fashion.png", "Clothing and shoes", true, now, now
            );
            AdminCategoryDetailResponse response2 = new AdminCategoryDetailResponse(
                    id2, "Old Category", null, "Archived", false, now, now
            );

            when(categoryRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of(cat1, cat2));
            when(objectStorageService.getPublicUrl("categories/fashion.png")).thenReturn("https://cdn.example.com/fashion.png");
            when(objectStorageService.getPublicUrl(null)).thenReturn(null);

            when(categoryMapper.toAdminDetailResponse(cat1, "https://cdn.example.com/fashion.png")).thenReturn(response1);
            when(categoryMapper.toAdminDetailResponse(cat2, null)).thenReturn(response2);

            List<AdminCategoryDetailResponse> result = categoryService.getAllCategoriesForAdmin();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).name()).isEqualTo("Fashion");
            assertThat(result.get(0).isActive()).isTrue();
            assertThat(result.get(1).name()).isEqualTo("Old Category");
            assertThat(result.get(1).isActive()).isFalse();

            verify(categoryRepository, times(1)).findAllByOrderByUpdatedAtDesc();
            verify(objectStorageService, times(1)).getPublicUrl("categories/fashion.png");
            verify(objectStorageService, times(1)).getPublicUrl(null);
            verify(categoryMapper, times(1)).toAdminDetailResponse(cat1, "https://cdn.example.com/fashion.png");
            verify(categoryMapper, times(1)).toAdminDetailResponse(cat2, null);
        }

        @Test
        @DisplayName("Should return empty list when no categories exist in database")
        void shouldReturnEmptyListWhenNoCategoriesExist() {
            when(categoryRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(Collections.emptyList());

            List<AdminCategoryDetailResponse> result = categoryService.getAllCategoriesForAdmin();

            assertThat(result).isEmpty();
            verify(categoryRepository, times(1)).findAllByOrderByUpdatedAtDesc();
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("getCategoryByIdForAdmin()")
    class GetCategoryByIdForAdminTests {

        @Test
        @DisplayName("Should return admin category detail when category exists (even if inactive)")
        void shouldReturnCategoryDetailWhenCategoryExists() {
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();
            Category category = Category.builder()
                    .id(categoryId)
                    .name("Fashion")
                    .imageKey("categories/fashion.png")
                    .description("Clothing and shoes")
                    .isActive(false)
                    .build();

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    categoryId, "Fashion", "https://cdn.example.com/fashion.png", "Clothing and shoes", false, now, now
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
            when(objectStorageService.getPublicUrl("categories/fashion.png")).thenReturn("https://cdn.example.com/fashion.png");
            when(categoryMapper.toAdminDetailResponse(category, "https://cdn.example.com/fashion.png")).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.getCategoryByIdForAdmin(categoryId);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(categoryId);
            assertThat(result.name()).isEqualTo("Fashion");
            assertThat(result.isActive()).isFalse();

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(objectStorageService, times(1)).getPublicUrl("categories/fashion.png");
            verify(categoryMapper, times(1)).toAdminDetailResponse(category, "https://cdn.example.com/fashion.png");
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when category does not exist in database")
        void shouldThrowExceptionWhenCategoryNotFound() {
            UUID categoryId = UUID.randomUUID();
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.getCategoryByIdForAdmin(categoryId))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryRepository, times(1)).findById(categoryId);
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("createCategory()")
    class CreateCategoryTests {

        @Test
        @DisplayName("Should successfully create category when request is valid and name is unique")
        void shouldCreateCategorySuccessfully() {
            AdminCategoryRequest request = new AdminCategoryRequest(
                    "  Books & Stationery  ",
                    "  categories/books.png  ",
                    "  Books, notebooks and pens  ",
                    true
            );

            UUID generatedId = UUID.randomUUID();
            Instant now = Instant.now();
            Category savedCategory = Category.builder()
                    .id(generatedId)
                    .name("Books & Stationery")
                    .imageKey("categories/books.png")
                    .description("Books, notebooks and pens")
                    .isActive(true)
                    .build();

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    generatedId, "Books & Stationery", "https://cdn.example.com/books.png",
                    "Books, notebooks and pens", true, now, now
            );

            when(categoryRepository.existsByNameIgnoreCase("Books & Stationery")).thenReturn(false);
            when(categoryMapper.toEntity(request)).thenReturn(savedCategory);
            when(categoryRepository.save(savedCategory)).thenReturn(savedCategory);
            when(objectStorageService.getPublicUrl("categories/books.png")).thenReturn("https://cdn.example.com/books.png");
            when(categoryMapper.toAdminDetailResponse(savedCategory, "https://cdn.example.com/books.png")).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.createCategory(request);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(generatedId);
            assertThat(result.name()).isEqualTo("Books & Stationery");
            assertThat(result.imageUrl()).isEqualTo("https://cdn.example.com/books.png");
            assertThat(result.isActive()).isTrue();

            verify(categoryRepository, times(1)).existsByNameIgnoreCase("Books & Stationery");
            verify(categoryMapper, times(1)).toEntity(request);
            verify(categoryRepository, times(1)).save(savedCategory);
            verify(objectStorageService, times(1)).getPublicUrl("categories/books.png");
            verify(categoryMapper, times(1)).toAdminDetailResponse(savedCategory, "https://cdn.example.com/books.png");
        }

        @Test
        @DisplayName("Should normalize blank imageKey and description to null")
        void shouldNormalizeBlanksToNull() {
            AdminCategoryRequest request = new AdminCategoryRequest(
                    "Toys",
                    "   ",
                    "   ",
                    false
            );

            UUID generatedId = UUID.randomUUID();
            Instant now = Instant.now();
            Category savedCategory = Category.builder()
                    .id(generatedId)
                    .name("Toys")
                    .imageKey(null)
                    .description(null)
                    .isActive(false)
                    .build();

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    generatedId, "Toys", null, null, false, now, now
            );

            when(categoryRepository.existsByNameIgnoreCase("Toys")).thenReturn(false);
            when(categoryMapper.toEntity(request)).thenReturn(savedCategory);
            when(categoryRepository.save(savedCategory)).thenReturn(savedCategory);
            when(objectStorageService.getPublicUrl(null)).thenReturn(null);
            when(categoryMapper.toAdminDetailResponse(savedCategory, null)).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.createCategory(request);

            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("Toys");
            assertThat(result.imageUrl()).isNull();
            assertThat(result.isActive()).isFalse();

            verify(categoryRepository, times(1)).existsByNameIgnoreCase("Toys");
            verify(categoryMapper, times(1)).toEntity(request);
            verify(categoryRepository, times(1)).save(savedCategory);
        }

        @Test
        @DisplayName("Should throw CATEGORY_NAME_ALREADY_EXISTS when category name already exists case-insensitively")
        void shouldThrowExceptionWhenCategoryNameAlreadyExists() {
            AdminCategoryRequest request = new AdminCategoryRequest(
                    "fashion",
                    null,
                    null,
                    true
            );

            when(categoryRepository.existsByNameIgnoreCase("fashion")).thenReturn(true);

            assertThatThrownBy(() -> categoryService.createCategory(request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NAME_ALREADY_EXISTS);

            verify(categoryRepository, times(1)).existsByNameIgnoreCase("fashion");
            verify(categoryRepository, never()).save(any());
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("updateCategory()")
    class UpdateCategoryTests {

        @Test
        @DisplayName("Should successfully update category when keeping same name (case-insensitive)")
        void shouldUpdateSuccessfullyWhenKeepingSameName() {
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category existingCategory = Category.builder()
                    .id(categoryId)
                    .name("Fashion")
                    .imageKey("categories/old-fashion.png")
                    .description("Old description")
                    .isActive(false)
                    .build();

            AdminCategoryRequest request = new AdminCategoryRequest(
                    "FASHION",
                    "categories/new-fashion.png",
                    "Updated description",
                    true
            );

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    categoryId, "FASHION", "https://cdn.example.com/new-fashion.png",
                    "Updated description", true, now, now
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
            doAnswer(invocation -> {
                existingCategory.setName(request.name());
                existingCategory.setImageKey(request.imageKey());
                existingCategory.setDescription(request.description());
                existingCategory.setActive(request.isActive());
                return null;
            }).when(categoryMapper).updateEntityFromRequest(request, existingCategory);
            when(categoryRepository.save(existingCategory)).thenReturn(existingCategory);
            when(objectStorageService.getPublicUrl("categories/new-fashion.png")).thenReturn("https://cdn.example.com/new-fashion.png");
            when(categoryMapper.toAdminDetailResponse(existingCategory, "https://cdn.example.com/new-fashion.png")).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.updateCategory(categoryId, request);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(categoryId);
            assertThat(result.name()).isEqualTo("FASHION");
            assertThat(result.imageUrl()).isEqualTo("https://cdn.example.com/new-fashion.png");
            assertThat(result.isActive()).isTrue();

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, never()).existsByNameIgnoreCaseAndIdNot(any(), any());
            verify(categoryMapper, times(1)).updateEntityFromRequest(request, existingCategory);
            verify(categoryRepository, times(1)).save(existingCategory);
            verify(objectStorageService, times(1)).getPublicUrl("categories/new-fashion.png");
            verify(categoryMapper, times(1)).toAdminDetailResponse(existingCategory, "https://cdn.example.com/new-fashion.png");
        }

        @Test
        @DisplayName("Should successfully update category when changing to a new unique name")
        void shouldUpdateSuccessfullyWhenNewUniqueName() {
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category existingCategory = Category.builder()
                    .id(categoryId)
                    .name("Fashion")
                    .imageKey("categories/fashion.png")
                    .description("Clothing")
                    .isActive(true)
                    .build();

            AdminCategoryRequest request = new AdminCategoryRequest(
                    "Trendy Fashion",
                    "categories/fashion.png",
                    "Updated fashion collection",
                    true
            );

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    categoryId, "Trendy Fashion", "https://cdn.example.com/fashion.png",
                    "Updated fashion collection", true, now, now
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
            when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Trendy Fashion", categoryId)).thenReturn(false);
            doAnswer(invocation -> {
                existingCategory.setName(request.name());
                existingCategory.setImageKey(request.imageKey());
                existingCategory.setDescription(request.description());
                existingCategory.setActive(request.isActive());
                return null;
            }).when(categoryMapper).updateEntityFromRequest(request, existingCategory);
            when(categoryRepository.save(existingCategory)).thenReturn(existingCategory);
            when(objectStorageService.getPublicUrl("categories/fashion.png")).thenReturn("https://cdn.example.com/fashion.png");
            when(categoryMapper.toAdminDetailResponse(existingCategory, "https://cdn.example.com/fashion.png")).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.updateCategory(categoryId, request);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(categoryId);
            assertThat(result.name()).isEqualTo("Trendy Fashion");

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, times(1)).existsByNameIgnoreCaseAndIdNot("Trendy Fashion", categoryId);
            verify(categoryMapper, times(1)).updateEntityFromRequest(request, existingCategory);
            verify(categoryRepository, times(1)).save(existingCategory);
        }

        @Test
        @DisplayName("Should throw CATEGORY_NAME_ALREADY_EXISTS when changing to a name already used by another category")
        void shouldThrowExceptionWhenNameExistsInAnotherCategory() {
            UUID categoryId = UUID.randomUUID();

            Category existingCategory = Category.builder()
                    .id(categoryId)
                    .name("Fashion")
                    .imageKey("categories/fashion.png")
                    .description("Clothing")
                    .isActive(true)
                    .build();

            AdminCategoryRequest request = new AdminCategoryRequest(
                    "Electronics",
                    null,
                    null,
                    true
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
            when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Electronics", categoryId)).thenReturn(true);

            assertThatThrownBy(() -> categoryService.updateCategory(categoryId, request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NAME_ALREADY_EXISTS);

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, times(1)).existsByNameIgnoreCaseAndIdNot("Electronics", categoryId);
            verify(categoryMapper, never()).updateEntityFromRequest(any(), any());
            verify(categoryRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when category id does not exist")
        void shouldThrowExceptionWhenCategoryNotFound() {
            UUID categoryId = UUID.randomUUID();
            AdminCategoryRequest request = new AdminCategoryRequest(
                    "Any Name",
                    null,
                    null,
                    true
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.updateCategory(categoryId, request))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, never()).existsByNameIgnoreCaseAndIdNot(any(), any());
            verify(categoryRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("updateCategoryStatus()")
    class UpdateCategoryStatusTests {

        @Test
        @DisplayName("Should update status on managed entity when category exists")
        void shouldUpdateStatusSuccessfullyWhenCategoryExists() {
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category existingCategory = Category.builder()
                    .id(categoryId)
                    .name("Fashion")
                    .imageKey("categories/fashion.png")
                    .description("Clothing")
                    .isActive(true)
                    .build();

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    categoryId, "Fashion", "https://cdn.example.com/fashion.png",
                    "Clothing", false, now, now
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
            when(objectStorageService.getPublicUrl("categories/fashion.png")).thenReturn("https://cdn.example.com/fashion.png");
            when(categoryMapper.toAdminDetailResponse(existingCategory, "https://cdn.example.com/fashion.png")).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.updateCategoryStatus(categoryId, false);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(categoryId);
            assertThat(result.isActive()).isFalse();
            assertThat(existingCategory.isActive()).isFalse();

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, never()).save(any());
            verify(objectStorageService, times(1)).getPublicUrl("categories/fashion.png");
            verify(categoryMapper, times(1)).toAdminDetailResponse(existingCategory, "https://cdn.example.com/fashion.png");
        }

        @Test
        @DisplayName("Should be idempotent and not call save when status is unchanged")
        void shouldBeIdempotentWhenStatusIsUnchanged() {
            UUID categoryId = UUID.randomUUID();
            Instant now = Instant.now();

            Category existingCategory = Category.builder()
                    .id(categoryId)
                    .name("Electronics")
                    .imageKey("categories/electronics.png")
                    .description("Gadgets")
                    .isActive(false)
                    .build();

            AdminCategoryDetailResponse expectedResponse = new AdminCategoryDetailResponse(
                    categoryId, "Electronics", "https://cdn.example.com/electronics.png",
                    "Gadgets", false, now, now
            );

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
            when(objectStorageService.getPublicUrl("categories/electronics.png")).thenReturn("https://cdn.example.com/electronics.png");
            when(categoryMapper.toAdminDetailResponse(existingCategory, "https://cdn.example.com/electronics.png")).thenReturn(expectedResponse);

            AdminCategoryDetailResponse result = categoryService.updateCategoryStatus(categoryId, false);

            assertThat(result).isNotNull();
            assertThat(result.isActive()).isFalse();

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, never()).save(any());
            verify(objectStorageService, times(1)).getPublicUrl("categories/electronics.png");
            verify(categoryMapper, times(1)).toAdminDetailResponse(existingCategory, "https://cdn.example.com/electronics.png");
        }

        @Test
        @DisplayName("Should throw CATEGORY_NOT_FOUND when category id does not exist")
        void shouldThrowExceptionWhenCategoryNotFound() {
            UUID categoryId = UUID.randomUUID();
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.updateCategoryStatus(categoryId, true))
                    .isInstanceOf(AppException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);

            verify(categoryRepository, times(1)).findById(categoryId);
            verify(categoryRepository, never()).save(any());
            verifyNoInteractions(objectStorageService);
            verifyNoInteractions(categoryMapper);
        }
    }
}

