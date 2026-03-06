package com.rewardportal.service;

import com.rewardportal.model.Category;
import com.rewardportal.model.Item;

import java.util.List;

public interface CatalogService {
    List<Category> getAllCategories();
    List<Item> getItemsByCategory(Long categoryId);
    Item getItemById(Long itemId);
    Item createItem(java.util.Map<String, Object> itemData);
    Item updateItem(Long itemId, java.util.Map<String, Object> itemData);
    void deleteItem(Long itemId);
    void setItemAvailability(Long itemId, boolean available);
}
