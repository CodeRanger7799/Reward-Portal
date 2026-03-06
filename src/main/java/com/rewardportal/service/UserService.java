package com.rewardportal.service;

import com.rewardportal.model.User;

import java.math.BigDecimal;

public interface UserService {
    User getUserById(Long userId);
    User getUserByUsername(String username);
    BigDecimal getRewardPointsBalance(Long userId);
    void updateRewardPoints(Long userId, BigDecimal points, String bankSystemId);
}
