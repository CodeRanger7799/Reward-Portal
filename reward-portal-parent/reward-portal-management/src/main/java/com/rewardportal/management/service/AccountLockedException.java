package com.rewardportal.management.service;

/**
 * Exception thrown when attempting to authenticate with a locked account.
 * Account lockout occurs after 5 consecutive failed login attempts within 15 minutes.
 */
public class AccountLockedException extends RuntimeException {
    
    private final Long userId;
    private final String username;
    
    public AccountLockedException(Long userId, String username, String message) {
        super(message);
        this.userId = userId;
        this.username = username;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public String getUsername() {
        return username;
    }
}
