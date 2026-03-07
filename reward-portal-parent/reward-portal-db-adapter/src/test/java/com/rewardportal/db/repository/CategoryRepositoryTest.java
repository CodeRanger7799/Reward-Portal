package com.rewardportal.db.repository;

import com.rewardportal.db.entity.CategoryEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for CategoryRepository.
 * Tests custom query methods with H2 in-memory database.
 */
@DataJpaTest
@ActiveProfiles("test")
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void findAllByOrderByDisplayOrderAsc_WithMultipleCategories_ReturnsOrderedList() {
        // Given: Multiple categories with different display orders
        CategoryEntity category1 = createCategory("Electronics", "Electronic devices", 3);
        CategoryEntity category2 = createCategory("Books", "Books and magazines", 1);
        CategoryEntity category3 = createCategory("Travel", "Travel packages", 2);
        
        categoryRepository.save(category1);
        categoryRepository.save(category2);
        categoryRepository.save(category3);

        // When: Finding all categories ordered by display order
        List<CategoryEntity> result = categoryRepository.findAllByOrderByDisplayOrderAsc();

        // Then: Categories are returned in ascending display order
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getName()).isEqualTo("Books");
        assertThat(result.get(0).getDisplayOrder()).isEqualTo(1);
        assertThat(result.get(1).getName()).isEqualTo("Travel");
        assertThat(result.get(1).getDisplayOrder()).isEqualTo(2);
        assertThat(result.get(2).getName()).isEqualTo("Electronics");
        assertThat(result.get(2).getDisplayOrder()).isEqualTo(3);
    }

    @Test
    void findAllByOrderByDisplayOrderAsc_WithSameDisplayOrder_ReturnsAllCategories() {
        // Given: Multiple categories with same display order
        CategoryEntity category1 = createCategory("Category A", "Description A", 1);
        CategoryEntity category2 = createCategory("Category B", "Description B", 1);
        CategoryEntity category3 = createCategory("Category C", "Description C", 1);
        
        categoryRepository.save(category1);
        categoryRepository.save(category2);
        categoryRepository.save(category3);

        // When: Finding all categories
        List<CategoryEntity> result = categoryRepository.findAllByOrderByDisplayOrderAsc();

        // Then: All categories are returned
        assertThat(result).hasSize(3);
        assertThat(result).extracting(CategoryEntity::getDisplayOrder)
                .containsOnly(1);
    }

    @Test
    void findAllByOrderByDisplayOrderAsc_WithEmptyDatabase_ReturnsEmptyList() {
        // Given: No categories in database

        // When: Finding all categories
        List<CategoryEntity> result = categoryRepository.findAllByOrderByDisplayOrderAsc();

        // Then: Empty list is returned
        assertThat(result).isEmpty();
    }

    @Test
    void findAllByOrderByDisplayOrderAsc_WithSingleCategory_ReturnsSingleItem() {
        // Given: Single category exists
        CategoryEntity category = createCategory("Single Category", "Only category", 1);
        categoryRepository.save(category);

        // When: Finding all categories
        List<CategoryEntity> result = categoryRepository.findAllByOrderByDisplayOrderAsc();

        // Then: Single category is returned
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Single Category");
    }

    @Test
    void findAllByOrderByDisplayOrderAsc_WithZeroDisplayOrder_IncludesInResults() {
        // Given: Categories including one with display order 0
        CategoryEntity category1 = createCategory("Zero Order", "Zero display order", 0);
        CategoryEntity category2 = createCategory("First Order", "First display order", 1);
        
        categoryRepository.save(category1);
        categoryRepository.save(category2);

        // When: Finding all categories
        List<CategoryEntity> result = categoryRepository.findAllByOrderByDisplayOrderAsc();

        // Then: Category with display order 0 comes first
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Zero Order");
        assertThat(result.get(0).getDisplayOrder()).isEqualTo(0);
        assertThat(result.get(1).getName()).isEqualTo("First Order");
    }

    @Test
    void findAllByOrderByDisplayOrderAsc_WithNegativeDisplayOrder_OrdersCorrectly() {
        // Given: Categories with negative display orders
        CategoryEntity category1 = createCategory("Negative", "Negative order", -1);
        CategoryEntity category2 = createCategory("Zero", "Zero order", 0);
        CategoryEntity category3 = createCategory("Positive", "Positive order", 1);
        
        categoryRepository.save(category1);
        categoryRepository.save(category2);
        categoryRepository.save(category3);

        // When: Finding all categories
        List<CategoryEntity> result = categoryRepository.findAllByOrderByDisplayOrderAsc();

        // Then: Categories are ordered correctly including negative values
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getDisplayOrder()).isEqualTo(-1);
        assertThat(result.get(1).getDisplayOrder()).isEqualTo(0);
        assertThat(result.get(2).getDisplayOrder()).isEqualTo(1);
    }

    /**
     * Helper method to create a test category entity.
     */
    private CategoryEntity createCategory(String name, String description, Integer displayOrder) {
        CategoryEntity category = new CategoryEntity();
        category.setName(name);
        category.setDescription(description);
        category.setDisplayOrder(displayOrder);
        return category;
    }
}
