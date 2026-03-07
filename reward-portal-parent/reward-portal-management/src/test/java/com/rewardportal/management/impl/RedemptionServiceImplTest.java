package com.rewardportal.management.impl;

import com.rewardportal.db.entity.CategoryEntity;
import com.rewardportal.db.entity.ItemEntity;
import com.rewardportal.db.entity.RedemptionEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.ItemRepository;
import com.rewardportal.db.repository.RedemptionRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.RedemptionMapper;
import com.rewardportal.management.service.InsufficientPointsException;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.model.dto.RedemptionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RedemptionServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class RedemptionServiceImplTest {
    
    @Mock
    private RedemptionRepository redemptionRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private ItemRepository itemRepository;
    
    @Mock
    private RedemptionMapper redemptionMapper;
    
    @InjectMocks
    private RedemptionServiceImpl redemptionService;
    
    private UserEntity testUser;
    private ItemEntity testItem;
    private CategoryEntity testCategory;
    
    @BeforeEach
    void setUp() {
        testCategory = new CategoryEntity();
        testCategory.setId(1L);
        testCategory.setName("Electronics");
        
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRewardPoints(new BigDecimal("10000.00"));
        
        testItem = new ItemEntity();
        testItem.setId(1L);
        testItem.setName("Wireless Headphones");
        testItem.setPointsRequired(new BigDecimal("5000.00"));
        testItem.setAvailable(true);
        testItem.setCategory(testCategory);
    }
    
    @Test
    void redeemItem_WithSufficientPoints_ShouldSucceed() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(itemRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(testItem));
        
        RedemptionEntity savedRedemption = new RedemptionEntity();
        savedRedemption.setId(1L);
        savedRedemption.setUser(testUser);
        savedRedemption.setItem(testItem);
        savedRedemption.setTransactionId("TXN20240115143022789456");
        savedRedemption.setPointsDeducted(new BigDecimal("5000.00"));
        savedRedemption.setRedeemedAt(LocalDateTime.now());
        
        when(redemptionRepository.save(any(RedemptionEntity.class))).thenReturn(savedRedemption);
        
        RedemptionDTO expectedDTO = new RedemptionDTO();
        expectedDTO.setId(1L);
        when(redemptionMapper.toDTO(savedRedemption)).thenReturn(expectedDTO);
        
        // Act
        RedemptionDTO result = redemptionService.redeemItem(1L, 1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(userRepository).save(testUser);
        verify(redemptionRepository).save(any(RedemptionEntity.class));
        assertEquals(new BigDecimal("5000.00"), testUser.getRewardPoints());
    }
    
    @Test
    void redeemItem_WithInsufficientPoints_ShouldThrowException() {
        // Arrange
        testUser.setRewardPoints(new BigDecimal("3000.00"));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(itemRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(testItem));
        
        // Act & Assert
        assertThrows(InsufficientPointsException.class, () -> {
            redemptionService.redeemItem(1L, 1L);
        });
        
        verify(userRepository, never()).save(any());
        verify(redemptionRepository, never()).save(any());
    }
    
    @Test
    void redeemItem_WithNonExistentUser_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            redemptionService.redeemItem(999L, 1L);
        });
    }
    
    @Test
    void redeemItem_WithNonExistentItem_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(itemRepository.findByIdWithCategory(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            redemptionService.redeemItem(1L, 999L);
        });
    }
    
    @Test
    void redeemItem_WithUnavailableItem_ShouldThrowException() {
        // Arrange
        testItem.setAvailable(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(itemRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(testItem));
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            redemptionService.redeemItem(1L, 1L);
        });
    }
    
    @Test
    void generateTransactionId_ShouldFollowCorrectFormat() {
        // Act
        String transactionId = redemptionService.generateTransactionId();
        
        // Assert
        assertNotNull(transactionId);
        assertTrue(transactionId.startsWith("TXN"));
        assertTrue(transactionId.length() >= 20); // TXN + 17 digits timestamp + 3 random digits
    }
    
    @Test
    void generateTransactionId_ShouldGenerateUniqueIds() {
        // Act
        String id1 = redemptionService.generateTransactionId();
        String id2 = redemptionService.generateTransactionId();
        
        // Assert
        assertNotEquals(id1, id2);
    }
    
    @Test
    void getRedemptionHistory_ShouldReturnPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        
        RedemptionEntity redemption1 = new RedemptionEntity();
        redemption1.setId(1L);
        redemption1.setTransactionId("TXN20240115143022789456");
        
        RedemptionEntity redemption2 = new RedemptionEntity();
        redemption2.setId(2L);
        redemption2.setTransactionId("TXN20240115143022789457");
        
        Page<RedemptionEntity> entityPage = new PageImpl<>(List.of(redemption1, redemption2));
        when(redemptionRepository.findByUserIdOrderByRedeemedAtDesc(1L, pageable)).thenReturn(entityPage);
        
        RedemptionDTO dto1 = new RedemptionDTO();
        dto1.setId(1L);
        RedemptionDTO dto2 = new RedemptionDTO();
        dto2.setId(2L);
        
        when(redemptionMapper.toDTO(redemption1)).thenReturn(dto1);
        when(redemptionMapper.toDTO(redemption2)).thenReturn(dto2);
        
        // Act
        Page<RedemptionDTO> result = redemptionService.getRedemptionHistory(1L, pageable);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
        assertEquals(2L, result.getContent().get(1).getId());
    }
}
