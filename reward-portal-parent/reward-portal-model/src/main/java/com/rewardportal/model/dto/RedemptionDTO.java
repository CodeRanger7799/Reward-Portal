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
public class RedemptionDTO {
    private Long id;
    private UserDTO user;
    private ItemDTO item;
    private String transactionId;
    private BigDecimal pointsDeducted;
    private LocalDateTime redeemedAt;
}
