package com.rewardportal.db.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JPA Entity for bank_systems table.
 * Represents external banking systems that integrate with the reward portal.
 */
@Entity
@Table(name = "bank_systems")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankSystemEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    
    @Column(name = "api_key", nullable = false, unique = true, length = 255)
    private String apiKey;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @Column(name = "ip_whitelist")
    private String ipWhitelist;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
