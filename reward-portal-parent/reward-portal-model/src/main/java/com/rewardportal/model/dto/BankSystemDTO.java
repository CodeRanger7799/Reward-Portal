package com.rewardportal.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankSystemDTO {
    private Long id;
    private String name;
    private String apiKey;
    private Boolean active;
    private String ipWhitelist;
    private LocalDateTime createdAt;
}
