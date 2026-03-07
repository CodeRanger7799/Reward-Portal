package com.rewardportal.db.repository;

import com.rewardportal.db.entity.CategoryEntity;
import com.rewardportal.db.entity.ItemEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for ItemRepository.
 * Tests custom query methods with H2 in-memory database.
 */
@DataJpaTest
@ActiveProfiles("test")
class ItemRepositoryTest {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private CategoryEntity electronicsCategory;
    private CategoryEntity booksCategory;

    @BeforeEach
    void setUp() {
        // Create test categories
        electronicsCategory = new CategoryEntity();
        electronicsCategory.setName("Electronics");
        electronicsCategory.setDescription("Electronic devices");
        electronicsCategory.setDisplayOrder(1);
        electronicsCategory = categoryRepository.save(electronicsCategory);

        booksCategory = new CategoryEntity();
        booksCategory.setName("Books");
        booksCategory.setDescription("Books and magazines");
        booksCategory.setDisplayOrder(2);
        booksCategory = categoryRepository.save(booksCategory);
    }

    @Test
    void findAvailableItemsByCategory_WithAvailableItems_ReturnsOnlyAvailableItems() {
        // Given: Multiple items in a category, some available and some not
        ItemEntity availableItem1 = createItem("Laptop", electronicsCategory, new BigDecimal("5000.00"), true);
        ItemEntity availableItem2 = createItem("Headphones", electronicsCategory, new BigDecimal("1000.00"), true);
        ItemEntity unavailableItem = createItem("Old Phone", electronicsCategory, new BigDecimal("2000.00"), false);
        
        itemRepository.save(availableItem1);
        itemRepository.save(availableItem2);
        itemRepository.save(unavailableItem);

        // When: Finding available items by category
        List<ItemEntity> result = itemRepository.findAvailableItemsByCategory(electronicsCategory.getId());

        // Then: Only available items are returned
        assertThat(result).hasSize(2);
        assertThat(result).extracting(ItemEntity::getName)
                .containsExactlyInAnyOrder("Laptop", "Headphones");
        assertThat(result).allMatch(ItemEntity::getAvailable);
    }

    @Test
    void findAvailableItemsByCategory_WithNoAvailableItems_ReturnsEmptyList() {
        // Given: Only unavailable items in category
        ItemEntity unavailableItem1 = createItem("Out of Stock 1", electronicsCategory, new BigDecimal("1000.00"), false);
        ItemEntity unavailableItem2 = createItem("Out of Stock 2", electronicsCategory, new BigDecimal("2000.00"), false);
        
        itemRepository.save(unavailableItem1);
        itemRepository.save(unavailableItem2);

        // When: Finding available items by category
        List<ItemEntity> result = itemRepository.findAvailableItemsByCategory(electronicsCategory.getId());

        // Then: Empty list is returned
        assertThat(result).isEmpty();
    }

    @Test
    void findAvailableItemsByCategory_WithNonExistentCategory_ReturnsEmptyList() {
        // Given: Items exist but not in the queried category
        ItemEntity item = createItem("Book", booksCategory, new BigDecimal("500.00"), true);
        itemRepository.save(item);

        // When: Finding available items for non-existent category
        List<ItemEntity> result = itemRepository.findAvailableItemsByCategory(999L);

        // Then: Empty list is returned
        assertThat(result).isEmpty();
    }

    @Test
    void findAvailableItemsByCategory_WithCategoryEagerlyLoaded_LoadsCategoryData() {
        // Given: Available items in category
        ItemEntity item = createItem("Tablet", electronicsCategory, new BigDecimal("3000.00"), true);
        itemRepository.save(item);

        // When: Finding available items by category
        List<ItemEntity> result = itemRepository.findAvailableItemsByCategory(electronicsCategory.getId());

        // Then: Category is eagerly loaded
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isNotNull();
        assertThat(result.get(0).getCategory().getName()).isEqualTo("Electronics");
        assertThat(result.get(0).getCategory().getDescription()).isEqualTo("Electronic devices");
    }

    @Test
    void findAvailableItemsByCategory_WithMultipleCategories_ReturnsOnlyRequestedCategory() {
        // Given: Items in different categories
        ItemEntity electronicsItem = createItem("Laptop", electronicsCategory, new BigDecimal("5000.00"), true);
        ItemEntity bookItem = createItem("Novel", booksCategory, new BigDecimal("500.00"), true);
        
        itemRepository.save(electronicsItem);
        itemRepository.save(bookItem);

        // When: Finding available items for electronics category
        List<ItemEntity> result = itemRepository.findAvailableItemsByCategory(electronicsCategory.getId());

        // Then: Only electronics items are returned
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Laptop");
        assertThat(result.get(0).getCategory().getName()).isEqualTo("Electronics");
    }

    @Test
    void findByIdWithCategory_WithExistingItem_ReturnsItemWithCategory() {
        // Given: An item exists
        ItemEntity item = createItem("Smartphone", electronicsCategory, new BigDecimal("4000.00"), true);
        ItemEntity savedItem = itemRepository.save(item);

        // When: Finding item by ID with category
        Optional<ItemEntity> result = itemRepository.findByIdWithCategory(savedItem.getId());

        // Then: Item is found with category eagerly loaded
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Smartphone");
        assertThat(result.get().getCategory()).isNotNull();
        assertThat(result.get().getCategory().getName()).isEqualTo("Electronics");
    }

    @Test
    void findByIdWithCategory_WithNonExistentItem_ReturnsEmpty() {
        // Given: No item with the ID exists

        // When: Finding item by non-existent ID
        Optional<ItemEntity> result = itemRepository.findByIdWithCategory(999L);

        // Then: Empty optional is returned
        assertThat(result).isEmpty();
    }

    @Test
    void findByIdWithCategory_WithUnavailableItem_ReturnsItem() {
        // Given: An unavailable item exists
        ItemEntity item = createItem("Discontinued Product", electronicsCategory, new BigDecimal("1000.00"), false);
        ItemEntity savedItem = itemRepository.save(item);

        // When: Finding item by ID
        Optional<ItemEntity> result = itemRepository.findByIdWithCategory(savedItem.getId());

        // Then: Item is found even though it's unavailable
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Discontinued Product");
        assertThat(result.get().getAvailable()).isFalse();
    }

    @Test
    void save_WithNewItem_PersistsItem() {
        // Given: A new item
        ItemEntity item = createItem("New Product", electronicsCategory, new BigDecimal("2500.00"), true);

        // When: Saving the item
        ItemEntity savedItem = itemRepository.save(item);

        // Then: Item is persisted with generated ID and timestamps
        assertThat(savedItem.getId()).isNotNull();
        assertThat(savedItem.getCreatedAt()).isNotNull();
        assertThat(savedItem.getName()).isEqualTo("New Product");
        assertThat(savedItem.getPointsRequired()).isEqualByComparingTo(new BigDecimal("2500.00"));
    }

    /**
     * Helper method to create a test item entity.
     */
    private ItemEntity createItem(String name, CategoryEntity category, BigDecimal pointsRequired, boolean available) {
        ItemEntity item = new ItemEntity();
        item.setName(name);
        item.setDescription("Description for " + name);
        item.setImageUrl("https://example.com/images/" + name.toLowerCase().replace(" ", "-") + ".jpg");
        item.setCategory(category);
        item.setPointsRequired(pointsRequired);
        item.setAvailable(available);
        item.setCreatedAt(LocalDateTime.now());
        return item;
    }
}
