package com.rewardportal.management.service;

import com.rewardportal.model.dto.UserDTO;

/**
 * Service interface for user authentication and account security.
 * Handles login authentication, account lockout, and login attempt tracking.
 */
public interface AuthenticationService {
    
    /**
     * Authenticate user with username and password.
     * Validates credentials, checks account lock status, and generates JWT token.
     * 
     * @param username the username
     * @param password the plain text password
     * @return LoginResponse containing JWT token and user information
     * @throws AccountLockedException if account is locked
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials are invalid
     */
    LoginResponse authenticate(String username, String password);
    
    /**
     * Record login attempt and check for account lockout.
     * Saves login attempt to database with success status and IP address.
     * 
     * @param username the username
     * @param success whether the login was successful
     * @param ipAddress the IP address of the login attempt
     */
    void recordLoginAttempt(String username, boolean success, String ipAddress);
    
    /**
     * Check if account should be locked based on failed attempts.
     * Account should be locked if there are 5 consecutive failed attempts within 15 minutes.
     * 
     * @param username the username to check
     * @return true if account should be locked
     */
    boolean shouldLockAccount(String username);
    
    /**
     * Lock user account for 30 minutes.
     * Sets account_locked=true and lock_until=now+30min.
     * 
     * @param userId the user ID to lock
     */
    void lockAccount(Long userId);
    
    /**
     * Check if account lock has expired.
     * Account is locked if lock_until > now.
     * 
     * @param user the user DTO to check
     * @return true if account is currently locked
     */
    boolean isAccountLocked(UserDTO user);
    
    /**
     * Response object for authentication containing JWT token and user information.
     */
    class LoginResponse {
        private final String token;
        private final Long userId;
        private final String username;
        private final Long expiresIn;
        
        public LoginResponse(String token, Long userId, String username, Long expiresIn) {
            this.token = token;
            this.userId = userId;
            this.username = username;
            this.expiresIn = expiresIn;
        }
        
        public String getToken() {
            return token;
        }
        
        public Long getUserId() {
            return userId;
        }
        
        public String getUsername() {
            return username;
        }
        
        public Long getExpiresIn() {
            return expiresIn;
        }
    }
}
