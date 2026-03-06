package com.rewardportal.service.impl;

import com.rewardportal.dao.CategoryDAO;
import com.rewardportal.dao.ItemDAO;
import com.rewardportal.model.Category;
import com.rewardportal.model.Item;
import com.rewardportal.service.CatalogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class CatalogServiceImpl implements CatalogService {

    private static final Logger logger = LoggerFactory.getLogger(CatalogServiceImpl.class);

    @Autowired
    private CategoryDAO categoryDAO;

    @Autowired
    private ItemDAO itemDAO;

    @Override
    public List<Category> getAllCategories() {
        logger.debug("Fetching all categories");
        return categoryDAO.findAll();
    }

    @Override
    public List<Item> getItemsByCategory(Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("categoryId must not be null");
        }
        logger.debug("Fetching items for categoryId={}", categoryId);
        return itemDAO.findByCategory(categoryId);
    }

    @Override
    public Item getItemById(Long itemId) {
        if (itemId == null) {
            throw new IllegalArgumentException("itemId must not be null");
        }
        return itemDAO.findById(itemId);
    }

    // Stubs for admin operations (Req 8) — implemented in task 8.1
    @Override
    public Item createItem(Map<String, Object> itemData) {
        throw new UnsupportedOperationException("createItem not yet implemented");
    }

    @Override
    public Item updateItem(Long itemId, Map<String, Object> itemData) {
        throw new UnsupportedOperationException("updateItem not yet implemented");
    }

    @Override
    public void deleteItem(Long itemId) {
        throw new UnsupportedOperationException("deleteItem not yet implemented");
    }

    @Override
    public void setItemAvailability(Long itemId, boolean available) {
        throw new UnsupportedOperationException("setItemAvailability not yet implemented");
    }
}
