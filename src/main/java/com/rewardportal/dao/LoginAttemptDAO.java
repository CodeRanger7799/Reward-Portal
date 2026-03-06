package com.rewardportal.dao;

import com.rewardportal.model.LoginAttempt;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginAttemptDAO {
    void save(LoginAttempt attempt);
    List<LoginAttempt> findRecentFailedAttempts(String username, LocalDateTime since);
    long countRecentFailures(String username, LocalDateTime since);
}
