package com.rewardportal.dao;

import com.rewardportal.model.Category;
import java.util.List;

public interface CategoryDAO {
    Category findById(Long id);
    List<Category> findAll();
}
