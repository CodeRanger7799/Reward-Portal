package com.rewardportal.facade.controller;

import com.rewardportal.api.model.PointsUpdateRequest;
import com.rewardportal.api.model.PointsUpdateResponse;
import com.rewardportal.facade.mapper.BankApiMapper;
import com.rewardportal.management.service.BankIntegrationService;
import com.rewardportal.management.service.UserService;
import com.rewardportal.model.dto.BankSystemDTO;
import com.rewardportal.model.dto.UserDTO;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * REST controller for bank system integration operations.
 * Handles points update endpoints for external bank systems.
 * Requires BANK_SYSTEM role for authentication.
 */
@RestController
@RequestMapping("/api/bank")
public class BankController {
    
    private static final Logger log = LoggerFactory.getLogger(BankController.class);
    
    private final BankIntegrationService bankIntegrationService;
    private final UserService userService;
    private final BankApiMapper bankApiMapper;
    
    public BankController(
            BankIntegrationService bankIntegrationService,
            UserService userService,
            BankApiMapper bankApiMapper) {
        this.bankIntegrationService = bankIntegrationService;
        this.userService = userService;
        this.bankApiMapper = bankApiMapper;
    }
    
    /**
     * Update user reward points from a bank system.
     * Requires bank system authentication with ROLE_BANK_SYSTEM.
     * 
     * @param request the points update request
     * @return PointsUpdateResponse with previous balance, points added, and new balance
     */
    @PostMapping("/points")
    @PreAuthorize("hasRole('BANK_SYSTEM')")
    public PointsUpdateResponse updateUserPoints(@Valid @RequestBody PointsUpdateRequest request) {
        
        log.info("Points update request for user ID: {} from bank system ID: {}", 
                request.getUserId(), request.getBankSystemId());
        
        // Validate that points are positive
        if (request.getPoints() < 0) {
            throw new IllegalArgumentException("Points value must be positive");
        }
        
        // Get user's current balance before update
        UserDTO userBefore = userService.getUserInfo(request.getUserId());
        BigDecimal previousBalance = userBefore.getRewardPoints();
        
        // Update user points
        BigDecimal pointsToAdd = BigDecimal.valueOf(request.getPoints());
        bankIntegrationService.updateUserPoints(
                request.getUserId(), 
                pointsToAdd, 
                request.getBankSystemId()
        );
        
        // Get user's new balance after update
        UserDTO userAfter = userService.getUserInfo(request.getUserId());
        BigDecimal newBalance = userAfter.getRewardPoints();
        
        // Create response
        PointsUpdateResponse response = bankApiMapper.toApiModel(
                request.getUserId(),
                previousBalance,
                pointsToAdd,
                newBalance,
                LocalDateTime.now()
        );
        
        log.info("Points update successful - User ID: {}, Previous: {}, Added: {}, New: {}", 
                request.getUserId(), previousBalance, pointsToAdd, newBalance);
        
        return response;
    }
}
