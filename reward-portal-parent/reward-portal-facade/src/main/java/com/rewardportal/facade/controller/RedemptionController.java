package com.rewardportal.facade.controller;

import com.rewardportal.api.model.RedemptionRequest;
import com.rewardportal.api.model.RedemptionResponse;
import com.rewardportal.facade.mapper.RedemptionApiMapper;
import com.rewardportal.management.service.RedemptionService;
import com.rewardportal.management.service.UserService;
import com.rewardportal.model.dto.RedemptionDTO;
import com.rewardportal.model.dto.UserDTO;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for redemption operations.
 * Handles item redemption endpoints.
 * All endpoints require authentication.
 */
@RestController
@RequestMapping("/api/redemptions")
public class RedemptionController {
    
    private static final Logger log = LoggerFactory.getLogger(RedemptionController.class);
    
    private final RedemptionService redemptionService;
    private final UserService userService;
    private final RedemptionApiMapper redemptionApiMapper;
    
    public RedemptionController(
            RedemptionService redemptionService,
            UserService userService,
            RedemptionApiMapper redemptionApiMapper) {
        this.redemptionService = redemptionService;
        this.userService = userService;
        this.redemptionApiMapper = redemptionApiMapper;
    }
    
    /**
     * Redeem an item using reward points.
     * Extracts user ID from SecurityContext and processes the redemption.
     * 
     * @param redemptionRequest the redemption request with item ID
     * @return RedemptionResponse with transaction details and remaining points
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RedemptionResponse> redeemItem(
            @Valid @RequestBody RedemptionRequest redemptionRequest) {
        
        // Extract user ID from SecurityContext
        Long userId = getCurrentUserId();
        
        log.info("Redemption request for item ID: {} by user ID: {}", 
                redemptionRequest.getItemId(), userId);
        
        // Process redemption
        RedemptionDTO redemptionDTO = redemptionService.redeemItem(userId, redemptionRequest.getItemId());
        
        // Get updated user info to retrieve remaining points
        UserDTO userDTO = userService.getUserInfo(userId);
        
        // Convert to API model
        RedemptionResponse response = redemptionApiMapper.toApiModel(
                redemptionDTO, 
                userDTO.getRewardPoints()
        );
        
        log.info("Redemption successful - Transaction ID: {}, Remaining points: {}", 
                redemptionDTO.getTransactionId(), userDTO.getRewardPoints());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Extract the current user ID from the SecurityContext.
     * 
     * @return the authenticated user's ID
     * @throws IllegalStateException if user is not authenticated
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof com.rewardportal.facade.security.UserPrincipal) {
            return ((com.rewardportal.facade.security.UserPrincipal) principal).getUserId();
        }
        
        throw new IllegalStateException("Invalid authentication principal type: " + principal.getClass().getName());
    }
}
