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
public class LoginAttemptDTO {
    private Long id;
    private String username;
    private Boolean success;
    private String ipAddress;
    private LocalDateTime timestamp;
}
