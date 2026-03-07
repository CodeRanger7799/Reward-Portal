package com.rewardportal.db.repository;

import com.rewardportal.db.entity.RedemptionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for RedemptionEntity.
 * Provides database access methods for redemption operations.
 */
@Repository
public interface RedemptionRepository extends JpaRepository<RedemptionEntity, Long> {
    
    /**
     * Find redemptions by user ID ordered by redeemed date in descending order.
     * Supports pagination.
     * 
     * @param userId the user ID to filter by
     * @param pageable pagination information
     * @return Page of redemptions for the user
     */
    Page<RedemptionEntity> findByUserIdOrderByRedeemedAtDesc(Long userId, Pageable pageable);
    
    /**
     * Check if a redemption with the given transaction ID exists.
     * Used to ensure transaction ID uniqueness.
     * 
     * @param transactionId the transaction ID to check
     * @return true if a redemption with this transaction ID exists
     */
    boolean existsByTransactionId(String transactionId);
}
