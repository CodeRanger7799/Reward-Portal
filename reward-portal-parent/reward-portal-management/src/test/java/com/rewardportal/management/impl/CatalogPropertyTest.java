package com.rewardportal.management.impl;

import com.rewardportal.db.entity.CategoryEntity;
import com.rewardportal.db.entity.ItemEntity;
import com.rewardportal.db.repository.CategoryRepository;
import com.rewardportal.db.repository.ItemRepository;
import com.rewardportal.management.mapper.CategoryMapper;
import com.rewardportal.management.mapper.ItemMapper;
import com.rewardportal.management.service.CatalogService;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.model.dto.CategoryDTO;
import com.rewardportal.model.dto.ItemDTO;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Positive;
import net.jqwik.api.constraints.StringLength;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for CatalogService.
 * Tests catalog browsing properties using jqwik for property-based testing.
 */
class CatalogPropertyTest {
    
    /**
     * Property 7: Categories are ordered by display order
     * Validates: Requirements 5.4
     * 
     * For any request to getAllCategories, the returned categories should be
     * sorted in ascending order by their display_order field.
     */
    @Property(tries = 100)
    void property_categoriesAreOrderedByDisplayOrder(
            @ForAll("categoryLists") List<CategoryEntity> categories
    ) {
        // Given: Mock dependencies
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        ItemMapper itemMapper = mock(ItemMapper.class);
        
        CatalogServiceImpl catalogService = new CatalogServiceImpl(
                categoryRepository,
                itemRepository,
                categoryMapper,
                itemMapper
        );
        
        // Sort categories by display order (simulating repository behavior)
        List<CategoryEntity> sortedCategories = categories.stream()
                .sorted(Comparator.comparing(CategoryEntity::getDisplayOrder))
                .collect(Collectors.toList());
        
        // Create corresponding DTOs with same display order
        List<CategoryDTO> categoryDTOs = sortedCategories.stream()
                .map(entity -> {
                    CategoryDTO dto = new CategoryDTO();
                    dto.setId(entity.getId());
                    dto.setName(entity.getName());
                    dto.setDisplayOrder(entity.getDisplayOrder());
                    return dto;
                })
                .collect(Collectors.toList());
        
        when(categoryRepository.findAllByOrderByDisplayOrderAsc()).thenReturn(sortedCategories);
        when(categoryMapper.toDTOList(sortedCategories)).thenReturn(categoryDTOs);
        
        // When: Get all categories
        List<CategoryDTO> result = catalogService.getAllCategories();
        
        // Then: Categories should be ordered by display_order in ascending order
        assertNotNull(result, "Result should not be null");
        assertEquals(categoryDTOs.size(), result.size(), "Result size should match");
        
        // Verify ordering
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(
                    result.get(i).getDisplayOrder() <= result.get(i + 1).getDisplayOrder(),
                    "Categories should be ordered by display_order in ascending order"
            );
        }
        
        // Verify repository method was called
        verify(categoryRepository, times(1)).findAllByOrderByDisplayOrderAsc();
    }
    
    /**
     * Property 8: Only available items are returned
     * Validates: Requirements 5.5
     * 
     * For any request to getItemsByCategory, all returned items should have
     * available = true.
     */
    @Property(tries = 100)
    void property_onlyAvailableItemsAreReturned(
            @ForAll @Positive Long categoryId,
            @ForAll("itemLists") List<ItemEntity> allItems
    ) {
        // Given: Mock dependencies
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        ItemMapper itemMapper = mock(ItemMapper.class);
        
        CatalogServiceImpl catalogService = new CatalogServiceImpl(
                categoryRepository,
                itemRepository,
                categoryMapper,
                itemMapper
        );
        
        // Filter only available items (simulating repository behavior)
        List<ItemEntity> availableItems = allItems.stream()
                .filter(ItemEntity::getAvailable)
                .collect(Collectors.toList());
        
        // Create corresponding DTOs
        List<ItemDTO> itemDTOs = availableItems.stream()
                .map(entity -> {
                    ItemDTO dto = new ItemDTO();
                    dto.setId(entity.getId());
                    dto.setName(entity.getName());
                    dto.setAvailable(entity.getAvailable());
                    dto.setPointsRequired(entity.getPointsRequired());
                    return dto;
                })
                .collect(Collectors.toList());
        
        when(categoryRepository.existsById(categoryId)).thenReturn(true);
        when(itemRepository.findAvailableItemsByCategory(categoryId)).thenReturn(availableItems);
        when(itemMapper.toDTOList(availableItems)).thenReturn(itemDTOs);
        
        // When: Get items by category
        List<ItemDTO> result = catalogService.getItemsByCategory(categoryId);
        
        // Then: All returned items should have available = true
        assertNotNull(result, "Result should not be null");
        
        for (ItemDTO item : result) {
            assertTrue(item.getAvailable(), "All returned items should have available = true");
        }
        
        // Verify repository methods were called
        verify(categoryRepository, times(1)).existsById(categoryId);
        verify(itemRepository, times(1)).findAvailableItemsByCategory(categoryId);
    }
    
    /**
     * Property 9: Item responses contain required fields
     * Validates: Requirements 5.6
     * 
     * For any item response, the DTO should include id, name, description,
     * imageUrl, pointsRequired, and category information.
     */
    @Property(tries = 100)
    void property_itemResponsesContainRequiredFields(
            @ForAll @Positive Long itemId,
            @ForAll @StringLength(min = 3, max = 100) String itemName,
            @ForAll @StringLength(min = 10, max = 500) String description,
            @ForAll @StringLength(min = 10, max = 200) String imageUrl,
            @ForAll @Positive @IntRange(min = 100, max = 100000) int points
    ) {
        // Given: Mock dependencies
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        ItemMapper itemMapper = mock(ItemMapper.class);
        
        CatalogServiceImpl catalogService = new CatalogServiceImpl(
                categoryRepository,
                itemRepository,
                categoryMapper,
                itemMapper
        );
        
        // Create category entity
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setId(1L);
        categoryEntity.setName("Test Category");
        
        // Create item entity with all required fields
        ItemEntity itemEntity = new ItemEntity();
        itemEntity.setId(itemId);
        itemEntity.setName(itemName);
        itemEntity.setDescription(description);
        itemEntity.setImageUrl(imageUrl);
        itemEntity.setPointsRequired(BigDecimal.valueOf(points));
        itemEntity.setAvailable(true);
        itemEntity.setCategory(categoryEntity);
        
        // Create category DTO
        CategoryDTO categoryDTO = new CategoryDTO();
        categoryDTO.setId(1L);
        categoryDTO.setName("Test Category");
        
        // Create item DTO with all required fields
        ItemDTO itemDTO = new ItemDTO();
        itemDTO.setId(itemId);
        itemDTO.setName(itemName);
        itemDTO.setDescription(description);
        itemDTO.setImageUrl(imageUrl);
        itemDTO.setPointsRequired(BigDecimal.valueOf(points));
        itemDTO.setAvailable(true);
        itemDTO.setCategory(categoryDTO);
        
        when(itemRepository.findByIdWithCategory(itemId)).thenReturn(java.util.Optional.of(itemEntity));
        when(itemMapper.toDTO(itemEntity)).thenReturn(itemDTO);
        
        // When: Get item by ID
        ItemDTO result = catalogService.getItemById(itemId);
        
        // Then: Response should include all required fields
        assertNotNull(result, "Result should not be null");
        assertNotNull(result.getId(), "Item ID should not be null");
        assertNotNull(result.getName(), "Item name should not be null");
        assertNotNull(result.getDescription(), "Item description should not be null");
        assertNotNull(result.getImageUrl(), "Item imageUrl should not be null");
        assertNotNull(result.getPointsRequired(), "Item pointsRequired should not be null");
        assertNotNull(result.getCategory(), "Item category should not be null");
        assertNotNull(result.getCategory().getId(), "Category ID should not be null");
        assertNotNull(result.getCategory().getName(), "Category name should not be null");
        
        // Verify values match
        assertEquals(itemId, result.getId());
        assertEquals(itemName, result.getName());
        assertEquals(description, result.getDescription());
        assertEquals(imageUrl, result.getImageUrl());
        assertEquals(BigDecimal.valueOf(points), result.getPointsRequired());
        
        // Verify repository method was called
        verify(itemRepository, times(1)).findByIdWithCategory(itemId);
    }
    
    // Arbitraries for generating test data
    
    @Provide
    Arbitrary<List<CategoryEntity>> categoryLists() {
        return Arbitraries.integers().between(1, 10).flatMap(size ->
                Combinators.combine(
                        Arbitraries.longs().between(1L, 1000L),
                        Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(50),
                        Arbitraries.integers().between(0, 100)
                ).as((id, name, displayOrder) -> {
                    CategoryEntity entity = new CategoryEntity();
                    entity.setId(id);
                    entity.setName(name);
                    entity.setDisplayOrder(displayOrder);
                    return entity;
                }).list().ofSize(size)
        );
    }
    
    @Provide
    Arbitrary<List<ItemEntity>> itemLists() {
        return Arbitraries.integers().between(1, 10).flatMap(size ->
                Combinators.combine(
                        Arbitraries.longs().between(1L, 1000L),
                        Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(50),
                        Arbitraries.integers().between(100, 10000),
                        Arbitraries.of(true, false)
                ).as((id, name, points, available) -> {
                    CategoryEntity categoryEntity = new CategoryEntity();
                    categoryEntity.setId(1L);
                    categoryEntity.setName("Test Category");
                    
                    ItemEntity entity = new ItemEntity();
                    entity.setId(id);
                    entity.setName(name);
                    entity.setPointsRequired(BigDecimal.valueOf(points));
                    entity.setAvailable(available);
                    entity.setCategory(categoryEntity);
                    return entity;
                }).list().ofSize(size)
        );
    }
}
