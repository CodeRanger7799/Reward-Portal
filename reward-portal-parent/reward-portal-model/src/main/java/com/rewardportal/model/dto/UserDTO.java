package com.rewardportal.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String passwordHash;
    private BankSystemDTO bankSystem;
    private BigDecimal rewardPoints;
    private Boolean accountLocked;
    private LocalDateTime lockUntil;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}
