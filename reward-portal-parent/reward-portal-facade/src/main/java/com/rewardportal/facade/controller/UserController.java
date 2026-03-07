package com.rewardportal.facade.controller;

import com.rewardportal.api.model.RedemptionHistoryResponse;
import com.rewardportal.api.model.UserInfoResponse;
import com.rewardportal.facade.mapper.UserApiMapper;
import com.rewardportal.management.service.RedemptionService;
import com.rewardportal.management.service.UserService;
import com.rewardportal.model.dto.RedemptionDTO;
import com.rewardportal.model.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for user dashboard operations.
 * Handles user information and redemption history endpoints.
 * All endpoints require authentication.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    
    private final UserService userService;
    private final RedemptionService redemptionService;
    private final UserApiMapper userApiMapper;
    
    public UserController(
            UserService userService,
            RedemptionService redemptionService,
            UserApiMapper userApiMapper) {
        this.userService = userService;
        this.redemptionService = redemptionService;
        this.userApiMapper = userApiMapper;
    }
    
    /**
     * Retrieve current user information.
     * Extracts user ID from SecurityContext.
     * 
     * @return UserInfoResponse with user details and points balance
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserInfoResponse getCurrentUserInfo() {
        Long userId = getCurrentUserId();
        
        log.debug("Fetching user info for user ID: {}", userId);
        
        UserDTO userDTO = userService.getUserInfo(userId);
        UserInfoResponse response = userApiMapper.toApiModel(userDTO);
        
        log.debug("Returning user info for username: {}", response.getUsername());
        return response;
    }
    
    /**
     * Retrieve redemption history for the current user with pagination.
     * 
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @return RedemptionHistoryResponse with paginated redemption history
     */
    @GetMapping("/me/redemptions")
    @PreAuthorize("isAuthenticated()")
    public RedemptionHistoryResponse getRedemptionHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Long userId = getCurrentUserId();
        
        log.debug("Fetching redemption history for user ID: {} (page: {}, size: {})", 
                userId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<RedemptionDTO> redemptionPage = redemptionService.getRedemptionHistory(userId, pageable);
        
        RedemptionHistoryResponse response = userApiMapper.toRedemptionHistoryResponse(redemptionPage);
        
        log.debug("Returning {} redemptions (page {} of {})", 
                response.getContent().size(), page, response.getTotalPages());
        
        return response;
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
