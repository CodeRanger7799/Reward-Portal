package com.rewardportal.service.impl;

import com.rewardportal.dao.UserDAO;
import com.rewardportal.model.User;
import com.rewardportal.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserDAO userDAO;

    @Override
    public User getUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId must not be null");
        }
        return userDAO.findById(userId);
    }

    @Override
    public User getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("username must not be null or empty");
        }
        return userDAO.findByUsername(username);
    }

    @Override
    public BigDecimal getRewardPointsBalance(Long userId) {
        User user = getUserById(userId);
        if (user == null) {
            logger.warn("getRewardPointsBalance called for unknown userId: {}", userId);
            return BigDecimal.ZERO;
        }
        BigDecimal balance = user.getRewardPoints();
        return balance != null ? balance : BigDecimal.ZERO;
    }

    @Override
    public void updateRewardPoints(Long userId, BigDecimal points, String bankSystemId) {
        User user = getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        user.setRewardPoints(points);
        userDAO.update(user);
        logger.info("Reward points updated for userId={} by bankSystemId={}: new balance={}",
                userId, bankSystemId, points);
    }
}
