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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of CatalogService for catalog operations.
 * Handles category and item browsing with proper error handling.
 */
@Service
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {
    
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final CategoryMapper categoryMapper;
    private final ItemMapper itemMapper;
    
    public CatalogServiceImpl(
            CategoryRepository categoryRepository,
            ItemRepository itemRepository,
            CategoryMapper categoryMapper,
            ItemMapper itemMapper) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.categoryMapper = categoryMapper;
        this.itemMapper = itemMapper;
    }
    
    @Override
    public List<CategoryDTO> getAllCategories() {
        List<CategoryEntity> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        return categoryMapper.toDTOList(categories);
    }
    
    @Override
    public List<ItemDTO> getItemsByCategory(Long categoryId) {
        // Verify category exists
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        
        List<ItemEntity> items = itemRepository.findAvailableItemsByCategory(categoryId);
        return itemMapper.toDTOList(items);
    }
    
    @Override
    public ItemDTO getItemById(Long itemId) {
        ItemEntity item = itemRepository.findByIdWithCategory(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + itemId));
        return itemMapper.toDTO(item);
    }
}
