package com.rewardportal.facade.controller;

import com.rewardportal.api.model.CategoryResponse;
import com.rewardportal.api.model.ItemResponse;
import com.rewardportal.facade.mapper.CatalogApiMapper;
import com.rewardportal.management.service.CatalogService;
import com.rewardportal.model.dto.CategoryDTO;
import com.rewardportal.model.dto.ItemDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for catalog browsing operations.
 * Handles category and item retrieval endpoints.
 * All endpoints require authentication.
 */
@RestController
@RequestMapping("/api")
public class CatalogController {
    
    private static final Logger log = LoggerFactory.getLogger(CatalogController.class);
    
    private final CatalogService catalogService;
    private final CatalogApiMapper catalogApiMapper;
    
    public CatalogController(CatalogService catalogService, CatalogApiMapper catalogApiMapper) {
        this.catalogService = catalogService;
        this.catalogApiMapper = catalogApiMapper;
    }
    
    /**
     * Retrieve all categories ordered by display order.
     * 
     * @return list of categories
     */
    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    public List<CategoryResponse> getAllCategories() {
        log.debug("Fetching all categories");
        
        List<CategoryDTO> categories = catalogService.getAllCategories();
        List<CategoryResponse> response = catalogApiMapper.toCategoryApiModelList(categories);
        
        log.debug("Returning {} categories", response.size());
        return response;
    }
    
    /**
     * Retrieve available items for a specific category.
     * 
     * @param categoryId the category ID
     * @return list of available items in the category
     */
    @GetMapping("/categories/{categoryId}/items")
    @PreAuthorize("isAuthenticated()")
    public List<ItemResponse> getItemsByCategory(@PathVariable Long categoryId) {
        log.debug("Fetching items for category ID: {}", categoryId);
        
        List<ItemDTO> items = catalogService.getItemsByCategory(categoryId);
        List<ItemResponse> response = catalogApiMapper.toItemApiModelList(items);
        
        log.debug("Returning {} items for category ID: {}", response.size(), categoryId);
        return response;
    }
    
    /**
     * Retrieve detailed information for a specific item.
     * 
     * @param itemId the item ID
     * @return item details with category information
     */
    @GetMapping("/items/{itemId}")
    @PreAuthorize("isAuthenticated()")
    public ItemResponse getItemById(@PathVariable Long itemId) {
        log.debug("Fetching item with ID: {}", itemId);
        
        ItemDTO item = catalogService.getItemById(itemId);
        ItemResponse response = catalogApiMapper.toApiModel(item);
        
        log.debug("Returning item: {}", response.getName());
        return response;
    }
}
