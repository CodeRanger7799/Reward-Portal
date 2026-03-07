package com.rewardportal.db.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA Entity for redemptions table.
 * Represents reward item redemption transactions by users.
 */
@Entity
@Table(name = "redemptions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;
    
    @Column(name = "transaction_id", nullable = false, unique = true, length = 30)
    private String transactionId;
    
    @Column(name = "points_deducted", nullable = false, precision = 10, scale = 2)
    private BigDecimal pointsDeducted;
    
    @Column(name = "redeemed_at", nullable = false, updatable = false)
    private LocalDateTime redeemedAt;
    
    @PrePersist
    protected void onCreate() {
        redeemedAt = LocalDateTime.now();
    }
}
