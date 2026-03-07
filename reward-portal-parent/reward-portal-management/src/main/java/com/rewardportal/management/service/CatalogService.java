package com.rewardportal.management.service;

import java.util.List;

import com.rewardportal.model.dto.CategoryDTO;
import com.rewardportal.model.dto.ItemDTO;

/**
 * Service interface for catalog operations.
 * Provides methods for browsing categories and items.
 */
public interface CatalogService {
    
    /**
     * Retrieve all categories ordered by display_order.
     * 
     * @return List of categories sorted by display order in ascending order
     */
    List<CategoryDTO> getAllCategories();
    
    /**
     * Retrieve available items for a category.
     * 
     * @param categoryId the category ID
     * @return List of available items in the category
     * @throws ResourceNotFoundException if category not found
     */
    List<ItemDTO> getItemsByCategory(Long categoryId);
    
    /**
     * Retrieve item details by ID.
     * 
     * @param itemId the item ID
     * @return Item details with category information
     * @throws ResourceNotFoundException if item not found
     */
    ItemDTO getItemById(Long itemId);
}
