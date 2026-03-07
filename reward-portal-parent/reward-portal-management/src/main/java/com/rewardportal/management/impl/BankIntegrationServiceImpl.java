package com.rewardportal.management.impl;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.BankSystemRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.BankSystemMapper;
import com.rewardportal.management.service.BankIntegrationService;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.model.dto.BankSystemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Implementation of BankIntegrationService interface.
 * Handles bank system authentication and points update operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BankIntegrationServiceImpl implements BankIntegrationService {
    
    private final UserRepository userRepository;
    private final BankSystemRepository bankSystemRepository;
    private final BankSystemMapper bankSystemMapper;
    
    /**
     * Update user reward points from a bank system.
     * Validates user and bank system existence, ensures points are positive,
     * adds points to user balance, and logs the operation.
     * 
     * @param userId the ID of the user to update
     * @param points the amount of points to add (must be positive)
     * @param bankSystemId the ID of the bank system making the request
     * @return BankSystemDTO containing the bank system information
     * @throws ResourceNotFoundException if user or bank system is not found
     * @throws IllegalArgumentException if points are negative
     */
    @Override
    @Transactional
    public BankSystemDTO updateUserPoints(Long userId, BigDecimal points, Long bankSystemId) {
        log.debug("Updating points for userId: {}, points: {}, bankSystemId: {}", 
                userId, points, bankSystemId);
        
        // Validate points are not negative
        if (points.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Attempted to add negative points: {} for userId: {}", points, userId);
            throw new IllegalArgumentException("Points value cannot be negative");
        }
        
        // Validate user exists
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));
        
        // Validate bank system exists
        BankSystemEntity bankSystemEntity = bankSystemRepository.findById(bankSystemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Bank system not found with id: " + bankSystemId));
        
        // Add points to user balance
        BigDecimal previousBalance = userEntity.getRewardPoints();
        BigDecimal newBalance = previousBalance.add(points);
        userEntity.setRewardPoints(newBalance);
        userRepository.save(userEntity);
        
        // Log the operation for audit purposes
        log.info("Points update successful - userId: {}, bankSystemId: {}, bankName: {}, " +
                "previousBalance: {}, pointsAdded: {}, newBalance: {}", 
                userId, bankSystemId, bankSystemEntity.getName(), 
                previousBalance, points, newBalance);
        
        // Return bank system information
        return bankSystemMapper.toDTO(bankSystemEntity);
    }
    
    /**
     * Validate bank system API key and check if the bank system is active.
     * 
     * @param apiKey the API key to validate
     * @return BankSystemEntity if the API key is valid and bank system is active
     * @throws ResourceNotFoundException if API key is invalid or bank system is not active
     */
    @Override
    @Transactional(readOnly = true)
    public BankSystemEntity validateApiKey(String apiKey) {
        log.debug("Validating API key");
        
        BankSystemEntity bankSystemEntity = bankSystemRepository.findActiveByApiKey(apiKey)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invalid API key or bank system is not active"));
        
        log.debug("API key validated successfully for bank system: {}", 
                bankSystemEntity.getName());
        
        return bankSystemEntity;
    }
}
