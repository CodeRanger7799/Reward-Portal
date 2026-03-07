package com.rewardportal.db.repository;

import com.rewardportal.db.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for CategoryEntity.
 * Provides database access methods for category operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    
    /**
     * Find all categories ordered by display order in ascending order.
     * 
     * @return List of categories sorted by display_order
     */
    List<CategoryEntity> findAllByOrderByDisplayOrderAsc();
}
