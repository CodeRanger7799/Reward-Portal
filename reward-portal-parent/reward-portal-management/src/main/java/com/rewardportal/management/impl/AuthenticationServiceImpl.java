package com.rewardportal.management.impl;

import com.rewardportal.db.entity.LoginAttemptEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.LoginAttemptRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.UserMapper;
import com.rewardportal.management.security.JwtTokenProvider;
import com.rewardportal.management.service.AccountLockedException;
import com.rewardportal.management.service.AuthenticationService;
import com.rewardportal.model.dto.UserDTO;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of AuthenticationService.
 * Handles user authentication, account lockout, and login attempt tracking.
 */
@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 30;
    private static final int FAILED_ATTEMPT_WINDOW_MINUTES = 15;
    
    private final UserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    
    public AuthenticationServiceImpl(
            UserRepository userRepository,
            LoginAttemptRepository loginAttemptRepository,
            JwtTokenProvider jwtTokenProvider,
            BCryptPasswordEncoder passwordEncoder,
            UserMapper userMapper) {
        this.userRepository = userRepository;
        this.loginAttemptRepository = loginAttemptRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }
    
    @Override
    @Transactional
    public LoginResponse authenticate(String username, String password) {
        // Find user by username
        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
        
        // Convert to DTO for lock check
        UserDTO userDTO = userMapper.toDTO(userEntity);
        
        // Check if account is locked
        if (isAccountLocked(userDTO)) {
            throw new AccountLockedException(
                    userEntity.getId(),
                    userEntity.getUsername(),
                    "Account is locked due to multiple failed login attempts. Please try again later."
            );
        }
        
        // Validate password
        if (!passwordEncoder.matches(password, userEntity.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        
        // Update last login timestamp
        userEntity.setLastLoginAt(LocalDateTime.now());
        userRepository.save(userEntity);
        
        // Generate JWT token
        String token = jwtTokenProvider.generateToken(userEntity.getId(), userEntity.getUsername());
        long expiresIn = jwtTokenProvider.getExpirationTime();
        
        return new LoginResponse(token, userEntity.getId(), userEntity.getUsername(), expiresIn);
    }
    
    @Override
    @Transactional
    public void recordLoginAttempt(String username, boolean success, String ipAddress) {
        LoginAttemptEntity loginAttempt = new LoginAttemptEntity();
        loginAttempt.setUsername(username);
        loginAttempt.setSuccess(success);
        loginAttempt.setIpAddress(ipAddress);
        loginAttempt.setTimestamp(LocalDateTime.now());
        
        loginAttemptRepository.save(loginAttempt);
        
        // Check if account should be locked after failed attempt
        if (!success && shouldLockAccount(username)) {
            userRepository.findByUsername(username).ifPresent(user -> {
                lockAccount(user.getId());
            });
        }
    }
    
    @Override
    public boolean shouldLockAccount(String username) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(FAILED_ATTEMPT_WINDOW_MINUTES);
        List<LoginAttemptEntity> failedAttempts = loginAttemptRepository.findFailedAttemptsSince(username, since);
        return failedAttempts.size() >= MAX_FAILED_ATTEMPTS;
    }
    
    @Override
    @Transactional
    public void lockAccount(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setAccountLocked(true);
        user.setLockUntil(LocalDateTime.now().plusMinutes(LOCKOUT_DURATION_MINUTES));
        userRepository.save(user);
    }
    
    @Override
    public boolean isAccountLocked(UserDTO user) {
        if (user.getAccountLocked() == null || !user.getAccountLocked()) {
            return false;
        }
        
        if (user.getLockUntil() == null) {
            return false;
        }
        
        // Account is locked if lock_until is in the future
        return user.getLockUntil().isAfter(LocalDateTime.now());
    }
}
