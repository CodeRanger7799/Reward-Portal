package com.rewardportal.service.impl;

import com.rewardportal.dao.LoginAttemptDAO;
import com.rewardportal.dao.UserDAO;
import com.rewardportal.model.AuthenticationResult;
import com.rewardportal.model.LoginAttempt;
import com.rewardportal.model.User;
import com.rewardportal.service.AuthenticationService;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    /** Maximum consecutive failures before account lockout. */
    static final int MAX_FAILED_ATTEMPTS = 3;

    /** Lock duration in minutes after exceeding max failures. */
    static final int LOCK_DURATION_MINUTES = 30;

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private LoginAttemptDAO loginAttemptDAO;

    /**
     * Authenticates a user by username and password.
     * <p>
     * Checks account lock status first, then verifies the BCrypt password hash.
     * Records the attempt and locks the account after MAX_FAILED_ATTEMPTS consecutive failures.
     */
    @Override
    public AuthenticationResult authenticate(String username, String password) {
        if (username == null || password == null) {
            return AuthenticationResult.invalidCredentials(MAX_FAILED_ATTEMPTS);
        }

        User user = userDAO.findByUsername(username);

        // Unknown username — record failure against the supplied name to prevent enumeration
        if (user == null) {
            recordLoginAttempt(username, false);
            return AuthenticationResult.invalidCredentials(MAX_FAILED_ATTEMPTS);
        }

        // Check lock status (auto-unlocks if lock window has expired)
        if (isAccountLocked(username)) {
            logger.warn("Login attempt on locked account: {}", username);
            return AuthenticationResult.accountLocked(user.getLockUntil());
        }

        boolean passwordMatches = BCrypt.checkpw(password, user.getPasswordHash());

        if (!passwordMatches) {
            recordLoginAttempt(username, false);

            // Count failures within the last LOCK_DURATION_MINUTES window
            long failures = loginAttemptDAO.countRecentFailures(
                    username, LocalDateTime.now().minusMinutes(LOCK_DURATION_MINUTES));

            if (failures >= MAX_FAILED_ATTEMPTS) {
                lockAccount(user);
                logger.warn("Account locked after {} failed attempts: {}", failures, username);
                return AuthenticationResult.accountLocked(user.getLockUntil());
            }

            int remaining = (int) (MAX_FAILED_ATTEMPTS - failures);
            logger.info("Failed login for '{}'. {} attempt(s) remaining.", username, remaining);
            return AuthenticationResult.invalidCredentials(remaining);
        }

        // Successful login
        recordLoginAttempt(username, true);
        user.setLastLoginAt(LocalDateTime.now());
        userDAO.update(user);
        logger.info("Successful login for '{}'", username);
        return AuthenticationResult.success(user);
    }

    /**
     * Persists a login attempt record.
     */
    @Override
    public void recordLoginAttempt(String username, boolean success) {
        LoginAttempt attempt = new LoginAttempt();
        attempt.setUsername(username);
        attempt.setSuccess(success);
        attempt.setTimestamp(LocalDateTime.now());
        loginAttemptDAO.save(attempt);
    }

    /**
     * Returns true if the account is currently locked.
     * Automatically clears an expired lock so the user can try again.
     */
    @Override
    public boolean isAccountLocked(String username) {
        User user = userDAO.findByUsername(username);
        if (user == null) {
            return false;
        }

        if (!Boolean.TRUE.equals(user.getAccountLocked())) {
            return false;
        }

        // Auto-unlock if the lock window has passed
        if (user.getLockUntil() != null && LocalDateTime.now().isAfter(user.getLockUntil())) {
            unlockAccount(username);
            return false;
        }

        return true;
    }

    /**
     * Clears the account lock flag and lockUntil timestamp.
     */
    @Override
    public void unlockAccount(String username) {
        User user = userDAO.findByUsername(username);
        if (user != null) {
            user.setAccountLocked(false);
            user.setLockUntil(null);
            userDAO.update(user);
            logger.info("Account unlocked: {}", username);
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void lockAccount(User user) {
        user.setAccountLocked(true);
        user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
        userDAO.update(user);
    }
}
