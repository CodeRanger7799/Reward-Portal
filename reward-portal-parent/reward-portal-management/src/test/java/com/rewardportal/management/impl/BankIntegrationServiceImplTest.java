package com.rewardportal.management.impl;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.BankSystemRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.BankSystemMapper;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.model.dto.BankSystemDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BankIntegrationServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class BankIntegrationServiceImplTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private BankSystemRepository bankSystemRepository;
    
    @Mock
    private BankSystemMapper bankSystemMapper;
    
    @InjectMocks
    private BankIntegrationServiceImpl bankIntegrationService;
    
    private UserEntity userEntity;
    private BankSystemEntity bankSystemEntity;
    private BankSystemDTO bankSystemDTO;
    
    @BeforeEach
    void setUp() {
        // Set up bank system entity
        bankSystemEntity = new BankSystemEntity();
        bankSystemEntity.setId(1L);
        bankSystemEntity.setName("Test Bank");
        bankSystemEntity.setApiKey("valid-api-key");
        bankSystemEntity.setActive(true);
        
        // Set up bank system DTO
        bankSystemDTO = BankSystemDTO.builder()
                .id(1L)
                .name("Test Bank")
                .apiKey("valid-api-key")
                .active(true)
                .build();
        
        // Set up user entity
        userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername("testuser");
        userEntity.setRewardPoints(new BigDecimal("1000.00"));
        userEntity.setBankSystem(bankSystemEntity);
    }
    
    @Test
    void updateUserPoints_WithValidData_UpdatesPointsSuccessfully() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("500.00");
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(bankSystemRepository.findById(1L)).thenReturn(Optional.of(bankSystemEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(bankSystemMapper.toDTO(bankSystemEntity)).thenReturn(bankSystemDTO);
        
        // When
        BankSystemDTO result = bankIntegrationService.updateUserPoints(1L, pointsToAdd, 1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Bank");
        assertThat(userEntity.getRewardPoints()).isEqualByComparingTo(new BigDecimal("1500.00"));
        
        verify(userRepository).findById(1L);
        verify(bankSystemRepository).findById(1L);
        verify(userRepository).save(userEntity);
        verify(bankSystemMapper).toDTO(bankSystemEntity);
    }
    
    @Test
    void updateUserPoints_WithNegativePoints_ThrowsIllegalArgumentException() {
        // Given
        BigDecimal negativePoints = new BigDecimal("-100.00");
        
        // When & Then
        assertThatThrownBy(() -> bankIntegrationService.updateUserPoints(1L, negativePoints, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Points value cannot be negative");
        
        verify(userRepository, never()).findById(any());
        verify(bankSystemRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void updateUserPoints_WithNonExistentUser_ThrowsResourceNotFoundException() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("500.00");
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> bankIntegrationService.updateUserPoints(999L, pointsToAdd, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with id: 999");
        
        verify(userRepository).findById(999L);
        verify(bankSystemRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void updateUserPoints_WithNonExistentBankSystem_ThrowsResourceNotFoundException() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("500.00");
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(bankSystemRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> bankIntegrationService.updateUserPoints(1L, pointsToAdd, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Bank system not found with id: 999");
        
        verify(userRepository).findById(1L);
        verify(bankSystemRepository).findById(999L);
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void updateUserPoints_WithZeroPoints_UpdatesSuccessfully() {
        // Given
        BigDecimal zeroPoints = BigDecimal.ZERO;
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(bankSystemRepository.findById(1L)).thenReturn(Optional.of(bankSystemEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(bankSystemMapper.toDTO(bankSystemEntity)).thenReturn(bankSystemDTO);
        
        // When
        BankSystemDTO result = bankIntegrationService.updateUserPoints(1L, zeroPoints, 1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(userEntity.getRewardPoints()).isEqualByComparingTo(new BigDecimal("1000.00"));
        
        verify(userRepository).save(userEntity);
    }
    
    @Test
    void validateApiKey_WithValidActiveKey_ReturnsBankSystemEntity() {
        // Given
        String validApiKey = "valid-api-key";
        when(bankSystemRepository.findActiveByApiKey(validApiKey))
                .thenReturn(Optional.of(bankSystemEntity));
        
        // When
        BankSystemEntity result = bankIntegrationService.validateApiKey(validApiKey);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Bank");
        assertThat(result.getActive()).isTrue();
        
        verify(bankSystemRepository).findActiveByApiKey(validApiKey);
    }
    
    @Test
    void validateApiKey_WithInvalidKey_ThrowsResourceNotFoundException() {
        // Given
        String invalidApiKey = "invalid-api-key";
        when(bankSystemRepository.findActiveByApiKey(invalidApiKey))
                .thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> bankIntegrationService.validateApiKey(invalidApiKey))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Invalid API key or bank system is not active");
        
        verify(bankSystemRepository).findActiveByApiKey(invalidApiKey);
    }
    
    @Test
    void validateApiKey_WithInactiveBank_ThrowsResourceNotFoundException() {
        // Given
        String apiKey = "inactive-bank-key";
        when(bankSystemRepository.findActiveByApiKey(apiKey))
                .thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> bankIntegrationService.validateApiKey(apiKey))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Invalid API key or bank system is not active");
        
        verify(bankSystemRepository).findActiveByApiKey(apiKey);
    }
}
