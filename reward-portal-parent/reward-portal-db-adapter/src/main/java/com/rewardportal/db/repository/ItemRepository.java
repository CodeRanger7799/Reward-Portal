package com.rewardportal.db.repository;

import com.rewardportal.db.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for ItemEntity.
 * Provides database access methods for item operations.
 */
@Repository
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {
    
    /**
     * Find available items by category with category eagerly loaded.
     * Uses JOIN FETCH to avoid N+1 query problem.
     * Only returns items where available = true.
     * 
     * @param categoryId the category ID to filter by
     * @return List of available items in the category
     */
    @Query("SELECT i FROM ItemEntity i JOIN FETCH i.category WHERE i.category.id = :categoryId AND i.available = true")
    List<ItemEntity> findAvailableItemsByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * Find item by ID with category eagerly loaded.
     * Uses JOIN FETCH to avoid N+1 query problem.
     * 
     * @param itemId the item ID to search for
     * @return Optional containing the item with category if found
     */
    @Query("SELECT i FROM ItemEntity i JOIN FETCH i.category WHERE i.id = :itemId")
    Optional<ItemEntity> findByIdWithCategory(@Param("itemId") Long itemId);
}
