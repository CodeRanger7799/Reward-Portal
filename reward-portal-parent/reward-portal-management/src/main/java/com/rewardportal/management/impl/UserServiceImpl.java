package com.rewardportal.management.impl;

import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.UserMapper;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.management.service.UserService;
import com.rewardportal.model.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementation of UserService interface.
 * Provides user information retrieval and update operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    
    /**
     * Retrieve user information with bank system details.
     * Uses JOIN FETCH to eagerly load bank system to avoid N+1 queries.
     * 
     * @param userId the ID of the user to retrieve
     * @return UserDTO containing complete user information
     * @throws ResourceNotFoundException if user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserInfo(Long userId) {
        log.debug("Retrieving user info for userId: {}", userId);
        
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));
        
        // Convert entity to DTO using MapStruct mapper
        UserDTO userDTO = userMapper.toDTO(userEntity);
        
        log.debug("Successfully retrieved user info for userId: {}", userId);
        return userDTO;
    }
    
    /**
     * Update the user's last login timestamp to current time.
     * 
     * @param userId the ID of the user to update
     * @throws ResourceNotFoundException if user is not found
     */
    @Override
    @Transactional
    public void updateLastLogin(Long userId) {
        log.debug("Updating last login timestamp for userId: {}", userId);
        
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));
        
        userEntity.setLastLoginAt(LocalDateTime.now());
        userRepository.save(userEntity);
        
        log.debug("Successfully updated last login timestamp for userId: {}", userId);
    }
}
