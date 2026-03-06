package com.rewardportal.dao;

import com.rewardportal.model.Item;
import java.util.List;

public interface ItemDAO {
    Item findById(Long id);
    List<Item> findByCategory(Long categoryId);
    List<Item> findAll();
    void save(Item item);
    void update(Item item);
    void delete(Long id);
}
