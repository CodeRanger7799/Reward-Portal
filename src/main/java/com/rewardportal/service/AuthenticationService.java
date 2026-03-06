package com.rewardportal.service;

import com.rewardportal.model.AuthenticationResult;

public interface AuthenticationService {
    AuthenticationResult authenticate(String username, String password);
    void recordLoginAttempt(String username, boolean success);
    boolean isAccountLocked(String username);
    void unlockAccount(String username);
}
