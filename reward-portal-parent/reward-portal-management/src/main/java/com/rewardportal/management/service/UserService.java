package com.rewardportal.management.service;

import com.rewardportal.model.dto.UserDTO;

/**
 * Service interface for user-related operations.
 * Handles user information retrieval and updates.
 */
public interface UserService {
    
    /**
     * Retrieve user information including bank system details.
     * 
     * @param userId the ID of the user to retrieve
     * @return UserDTO containing user information
     * @throws ResourceNotFoundException if user is not found
     */
    UserDTO getUserInfo(Long userId);
    
    /**
     * Update the user's last login timestamp to current time.
     * 
     * @param userId the ID of the user to update
     * @throws ResourceNotFoundException if user is not found
     */
    void updateLastLogin(Long userId);
}
