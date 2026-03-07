package com.rewardportal.facade.exception;

/**
 * Exception thrown when a user attempts to login but their account is locked
 * due to excessive failed login attempts.
 * Results in HTTP 403 Forbidden response.
 */
public class AccountLockedException extends RuntimeException {
    
    public AccountLockedException(String message) {
        super(message);
    }
    
    public AccountLockedException(String message, Throwable cause) {
        super(message, cause);
    }
}
