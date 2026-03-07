package com.rewardportal.management.impl;

import com.rewardportal.db.entity.ItemEntity;
import com.rewardportal.db.entity.RedemptionEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.ItemRepository;
import com.rewardportal.db.repository.RedemptionRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.RedemptionMapper;
import com.rewardportal.management.service.InsufficientPointsException;
import com.rewardportal.management.service.RedemptionService;
import com.rewardportal.management.service.ResourceNotFoundException;
import com.rewardportal.model.dto.RedemptionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Implementation of RedemptionService.
 * Handles item redemption with transactional integrity.
 */
@Service
public class RedemptionServiceImpl implements RedemptionService {
    
    private final RedemptionRepository redemptionRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final RedemptionMapper redemptionMapper;
    private final Random random = new Random();
    
    public RedemptionServiceImpl(
            RedemptionRepository redemptionRepository,
            UserRepository userRepository,
            ItemRepository itemRepository,
            RedemptionMapper redemptionMapper) {
        this.redemptionRepository = redemptionRepository;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.redemptionMapper = redemptionMapper;
    }
    
    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public RedemptionDTO redeemItem(Long userId, Long itemId) {
        // Fetch user
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Fetch item with category
        ItemEntity item = itemRepository.findByIdWithCategory(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + itemId));
        
        // Verify item is available
        if (!item.getAvailable()) {
            throw new ResourceNotFoundException("Item is not available for redemption");
        }
        
        // Verify sufficient points
        if (user.getRewardPoints().compareTo(item.getPointsRequired()) < 0) {
            throw new InsufficientPointsException(
                    String.format("Insufficient points. Required: %s, Available: %s",
                            item.getPointsRequired(), user.getRewardPoints()));
        }
        
        // Deduct points from user
        BigDecimal newBalance = user.getRewardPoints().subtract(item.getPointsRequired());
        user.setRewardPoints(newBalance);
        userRepository.save(user);
        
        // Generate unique transaction ID
        String transactionId = generateTransactionId();
        
        // Create redemption record
        RedemptionEntity redemption = new RedemptionEntity();
        redemption.setUser(user);
        redemption.setItem(item);
        redemption.setTransactionId(transactionId);
        redemption.setPointsDeducted(item.getPointsRequired());
        redemption.setRedeemedAt(LocalDateTime.now());
        
        RedemptionEntity savedRedemption = redemptionRepository.save(redemption);
        
        // Convert to DTO and return
        return redemptionMapper.toDTO(savedRedemption);
    }
    
    @Override
    public String generateTransactionId() {
        // Format: "TXN" + YYYYMMDDHHmmssSSS + random 3 digits
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        String timestamp = now.format(formatter);
        int randomDigits = random.nextInt(1000); // 0-999
        return String.format("TXN%s%03d", timestamp, randomDigits);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<RedemptionDTO> getRedemptionHistory(Long userId, Pageable pageable) {
        Page<RedemptionEntity> redemptions = redemptionRepository
                .findByUserIdOrderByRedeemedAtDesc(userId, pageable);
        return redemptions.map(redemptionMapper::toDTO);
    }
}
