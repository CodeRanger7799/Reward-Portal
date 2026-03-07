package com.rewardportal.management.service;

import java.math.BigDecimal;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.model.dto.BankSystemDTO;

/**
 * Service interface for bank system integration operations.
 * Handles bank API authentication and points update operations.
 */
public interface BankIntegrationService {
    
    /**
     * Update user reward points from a bank system.
     * Validates that the user and bank system exist, and that points are positive.
     * Logs the operation for audit purposes.
     * 
     * @param userId the ID of the user to update
     * @param points the amount of points to add (must be positive)
     * @param bankSystemId the ID of the bank system making the request
     * @return BankSystemDTO containing the bank system information
     * @throws ResourceNotFoundException if user or bank system is not found
     * @throws IllegalArgumentException if points are negative
     */
    BankSystemDTO updateUserPoints(Long userId, BigDecimal points, Long bankSystemId);
    
    /**
     * Validate bank system API key and check if the bank system is active.
     * 
     * @param apiKey the API key to validate
     * @return BankSystemEntity if the API key is valid and bank system is active
     * @throws ResourceNotFoundException if API key is invalid or bank system is not active
     */
    BankSystemEntity validateApiKey(String apiKey);
}
