package com.rewardportal.management.impl;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.UserMapper;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.model.dto.BankSystemDTO;
import com.rewardportal.model.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private UserMapper userMapper;
    
    @InjectMocks
    private UserServiceImpl userService;
    
    private UserEntity userEntity;
    private UserDTO userDTO;
    private BankSystemEntity bankSystemEntity;
    
    @BeforeEach
    void setUp() {
        // Set up bank system
        bankSystemEntity = new BankSystemEntity();
        bankSystemEntity.setId(1L);
        bankSystemEntity.setName("Test Bank");
        bankSystemEntity.setApiKey("test-api-key");
        bankSystemEntity.setActive(true);
        
        // Set up user entity
        userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername("testuser");
        userEntity.setPasswordHash("$2a$10$hashedpassword");
        userEntity.setBankSystem(bankSystemEntity);
        userEntity.setRewardPoints(new BigDecimal("1000.00"));
        userEntity.setAccountLocked(false);
        userEntity.setLastLoginAt(LocalDateTime.now().minusDays(1));
        
        // Set up user DTO
        BankSystemDTO bankSystemDTO = BankSystemDTO.builder()
                .id(1L)
                .name("Test Bank")
                .build();
        
        userDTO = UserDTO.builder()
                .id(1L)
                .username("testuser")
                .bankSystem(bankSystemDTO)
                .rewardPoints(new BigDecimal("1000.00"))
                .accountLocked(false)
                .lastLoginAt(LocalDateTime.now().minusDays(1))
                .build();
    }
    
    @Test
    void getUserInfo_WhenUserExists_ReturnsUserDTO() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(userMapper.toDTO(userEntity)).thenReturn(userDTO);
        
        // When
        UserDTO result = userService.getUserInfo(1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getRewardPoints()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(result.getAccountLocked()).isFalse();
        
        verify(userRepository).findById(1L);
        verify(userMapper).toDTO(userEntity);
    }
    
    @Test
    void getUserInfo_WhenUserDoesNotExist_ThrowsResourceNotFoundException() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> userService.getUserInfo(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with id: 999");
        
        verify(userRepository).findById(999L);
        verify(userMapper, never()).toDTO(any());
    }
    
    @Test
    void updateLastLogin_WhenUserExists_UpdatesTimestamp() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        LocalDateTime beforeUpdate = LocalDateTime.now();
        
        // When
        userService.updateLastLogin(1L);
        
        // Then
        assertThat(userEntity.getLastLoginAt()).isAfterOrEqualTo(beforeUpdate);
        
        verify(userRepository).findById(1L);
        verify(userRepository).save(userEntity);
    }
    
    @Test
    void updateLastLogin_WhenUserDoesNotExist_ThrowsResourceNotFoundException() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> userService.updateLastLogin(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with id: 999");
        
        verify(userRepository).findById(999L);
        verify(userRepository, never()).save(any());
    }
}
