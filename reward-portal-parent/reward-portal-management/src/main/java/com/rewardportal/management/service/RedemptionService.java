package com.rewardportal.management.service;

import com.rewardportal.model.dto.RedemptionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for redemption operations.
 * Handles item redemption, transaction ID generation, and redemption history.
 */
public interface RedemptionService {
    
    /**
     * Redeem an item for a user.
     * Verifies sufficient points, deducts points, and creates a redemption record.
     * 
     * @param userId the ID of the user redeeming the item
     * @param itemId the ID of the item to redeem
     * @return the redemption DTO with transaction details
     * @throws InsufficientPointsException if user lacks sufficient points
     * @throws ResourceNotFoundException if item not found or unavailable
     */
    RedemptionDTO redeemItem(Long userId, Long itemId);
    
    /**
     * Generate a unique transaction ID.
     * Format: "TXN" + YYYYMMDDHHmmssSSS + random digits
     * 
     * @return the generated transaction ID
     */
    String generateTransactionId();
    
    /**
     * Retrieve redemption history for a user with pagination.
     * Results are ordered by redeemedAt in descending order.
     * 
     * @param userId the ID of the user
     * @param pageable pagination information
     * @return page of redemption DTOs
     */
    Page<RedemptionDTO> getRedemptionHistory(Long userId, Pageable pageable);
}
