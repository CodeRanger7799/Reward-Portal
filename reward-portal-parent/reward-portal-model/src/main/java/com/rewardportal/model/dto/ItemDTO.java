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
public class ItemDTO {
    private Long id;
    private CategoryDTO category;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal pointsRequired;
    private Boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
