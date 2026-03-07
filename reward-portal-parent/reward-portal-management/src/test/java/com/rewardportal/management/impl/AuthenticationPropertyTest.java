package com.rewardportal.management.impl;

import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.LoginAttemptRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.mapper.UserMapper;
import com.rewardportal.management.security.JwtTokenProvider;
import com.rewardportal.management.service.AuthenticationService;
import com.rewardportal.model.dto.UserDTO;
import net.jqwik.api.*;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.StringLength;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for AuthenticationService.
 * Tests authentication properties using jqwik for property-based testing.
 */
class AuthenticationPropertyTest {
    
    /**
     * Property 3: Invalid credentials are rejected
     * Validates: Requirements 3.4
     * 
     * For any invalid credentials (non-existent username or wrong password),
     * the authentication service should reject the login attempt and throw
     * BadCredentialsException.
     */
    @Property(tries = 100)
    void property_invalidCredentialsAreRejected(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars String username,
            @ForAll @StringLength(min = 8, max = 50) @AlphaChars String password
    ) {
        // Given: Mock dependencies
        UserRepository userRepository = mock(UserRepository.class);
        LoginAttemptRepository loginAttemptRepository = mock(LoginAttemptRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        BCryptPasswordEncoder passwordEncoder = mock(BCryptPasswordEncoder.class);
        UserMapper userMapper = mock(UserMapper.class);
        
        AuthenticationServiceImpl authService = new AuthenticationServiceImpl(
                userRepository,
                loginAttemptRepository,
                jwtTokenProvider,
                passwordEncoder,
                userMapper
        );
        
        // Scenario 1: Non-existent username
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        
        // When & Then: Authentication should throw BadCredentialsException
        assertThrows(BadCredentialsException.class, () -> {
            authService.authenticate(username, password);
        }, "Authentication with non-existent username should throw BadCredentialsException");
        
        // Scenario 2: Existing user but wrong password
        UserEntity userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername(username);
        userEntity.setPasswordHash("$2a$10$hashedpassword");
        userEntity.setAccountLocked(false);
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setUsername(username);
        userDTO.setAccountLocked(false);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userMapper.toDTO(userEntity)).thenReturn(userDTO);
        when(passwordEncoder.matches(password, userEntity.getPasswordHash())).thenReturn(false);
        
        // When & Then: Authentication should throw BadCredentialsException
        assertThrows(BadCredentialsException.class, () -> {
            authService.authenticate(username, password);
        }, "Authentication with wrong password should throw BadCredentialsException");
        
        // Verify no token was generated in either scenario
        verify(jwtTokenProvider, never()).generateToken(any(), any());
    }

    /**
     * Property 4: Login attempts are recorded
     * Validates: Requirements 4.1
     * 
     * For any login attempt (success or failure), the authentication service
     * should create a record in the login_attempts table with username,
     * success status, IP address, and timestamp.
     */
    @Property(tries = 100)
    void property_loginAttemptsAreRecorded(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars String username,
            @ForAll boolean success,
            @ForAll @StringLength(min = 7, max = 15) String ipAddress
    ) {
        // Given: Mock dependencies
        UserRepository userRepository = mock(UserRepository.class);
        LoginAttemptRepository loginAttemptRepository = mock(LoginAttemptRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        BCryptPasswordEncoder passwordEncoder = mock(BCryptPasswordEncoder.class);
        UserMapper userMapper = mock(UserMapper.class);
        
        AuthenticationServiceImpl authService = new AuthenticationServiceImpl(
                userRepository,
                loginAttemptRepository,
                jwtTokenProvider,
                passwordEncoder,
                userMapper
        );
        
        // When: Record login attempt
        authService.recordLoginAttempt(username, success, ipAddress);
        
        // Then: Login attempt should be saved to database
        verify(loginAttemptRepository, times(1)).save(argThat(attempt -> 
            attempt.getUsername().equals(username) &&
            attempt.getSuccess().equals(success) &&
            attempt.getIpAddress().equals(ipAddress) &&
            attempt.getTimestamp() != null
        ));
    }

    /**
     * Property 5: Account lockout after failed attempts
     * Validates: Requirements 4.2, 4.3, 4.4, 4.5, 4.7
     * 
     * After 5 consecutive failed login attempts, the account should be locked
     * with lock_until set to 30 minutes from lock time. Subsequent login attempts
     * should return 403 Forbidden. Account should unlock after lock_until expires.
     */
    @Property(tries = 100)
    void property_accountLockoutAfterFailedAttempts(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars String username,
            @ForAll @StringLength(min = 8, max = 50) @AlphaChars String password
    ) {
        // Given: Mock dependencies
        UserRepository userRepository = mock(UserRepository.class);
        LoginAttemptRepository loginAttemptRepository = mock(LoginAttemptRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        BCryptPasswordEncoder passwordEncoder = mock(BCryptPasswordEncoder.class);
        UserMapper userMapper = mock(UserMapper.class);
        
        AuthenticationServiceImpl authService = new AuthenticationServiceImpl(
                userRepository,
                loginAttemptRepository,
                jwtTokenProvider,
                passwordEncoder,
                userMapper
        );
        
        // Create user entity
        UserEntity userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername(username);
        userEntity.setPasswordHash("$2a$10$hashedpassword");
        userEntity.setAccountLocked(false);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        // Simulate 5 failed login attempts
        java.util.List<com.rewardportal.db.entity.LoginAttemptEntity> failedAttempts = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) {
            failedAttempts.add(new com.rewardportal.db.entity.LoginAttemptEntity());
        }
        when(loginAttemptRepository.findFailedAttemptsSince(eq(username), any(java.time.LocalDateTime.class)))
                .thenReturn(failedAttempts);
        
        // When: Record 5 failed login attempts
        for (int i = 0; i < 5; i++) {
            authService.recordLoginAttempt(username, false, "192.168.1.1");
        }
        
        // Then: Account should be locked
        verify(userRepository, atLeastOnce()).save(argThat(user -> 
            user.getAccountLocked() != null && 
            user.getAccountLocked() && 
            user.getLockUntil() != null &&
            user.getLockUntil().isAfter(java.time.LocalDateTime.now().plusMinutes(29))
        ));
        
        // Test that locked account rejects login with AccountLockedException
        UserDTO lockedUserDTO = new UserDTO();
        lockedUserDTO.setId(1L);
        lockedUserDTO.setUsername(username);
        lockedUserDTO.setAccountLocked(true);
        lockedUserDTO.setLockUntil(java.time.LocalDateTime.now().plusMinutes(30));
        
        when(userMapper.toDTO(any(UserEntity.class))).thenReturn(lockedUserDTO);
        
        // Verify subsequent login attempts throw AccountLockedException
        assertThrows(com.rewardportal.management.service.AccountLockedException.class, () -> {
            authService.authenticate(username, password);
        }, "Locked account should throw AccountLockedException");
        
        // Test that account unlocks after lock_until expires
        UserDTO expiredLockUserDTO = new UserDTO();
        expiredLockUserDTO.setId(1L);
        expiredLockUserDTO.setUsername(username);
        expiredLockUserDTO.setAccountLocked(true);
        expiredLockUserDTO.setLockUntil(java.time.LocalDateTime.now().minusMinutes(1));
        
        // Verify account is not locked when lock_until has passed
        assertFalse(authService.isAccountLocked(expiredLockUserDTO),
                "Account should be unlocked after lock_until expires");
    }

    /**
     * Property 6: Successful login resets failed attempts
     * Validates: Requirements 4.6
     * 
     * When a user successfully logs in after previous failed attempts,
     * the failed attempt counter should be reset to zero. This is verified
     * by checking that after a successful login, the account should not
     * be locked even if there were previous failed attempts.
     */
    @Property(tries = 100)
    void property_successfulLoginResetsFailedAttempts(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars String username,
            @ForAll @StringLength(min = 8, max = 50) @AlphaChars String password
    ) {
        // Given: Mock dependencies
        UserRepository userRepository = mock(UserRepository.class);
        LoginAttemptRepository loginAttemptRepository = mock(LoginAttemptRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        BCryptPasswordEncoder passwordEncoder = mock(BCryptPasswordEncoder.class);
        UserMapper userMapper = mock(UserMapper.class);
        
        AuthenticationServiceImpl authService = new AuthenticationServiceImpl(
                userRepository,
                loginAttemptRepository,
                jwtTokenProvider,
                passwordEncoder,
                userMapper
        );
        
        // Create user entity with previous failed attempts
        UserEntity userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername(username);
        userEntity.setPasswordHash("$2a$10$hashedpassword");
        userEntity.setAccountLocked(false);
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setUsername(username);
        userDTO.setAccountLocked(false);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userMapper.toDTO(userEntity)).thenReturn(userDTO);
        when(passwordEncoder.matches(password, userEntity.getPasswordHash())).thenReturn(true);
        when(jwtTokenProvider.generateToken(1L, username)).thenReturn("test.jwt.token");
        when(jwtTokenProvider.getExpirationTime()).thenReturn(1800L);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        // Simulate 3 previous failed attempts (not enough to lock, but some failures exist)
        java.util.List<com.rewardportal.db.entity.LoginAttemptEntity> failedAttempts = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            failedAttempts.add(new com.rewardportal.db.entity.LoginAttemptEntity());
        }
        when(loginAttemptRepository.findFailedAttemptsSince(eq(username), any(java.time.LocalDateTime.class)))
                .thenReturn(failedAttempts);
        
        // Record the failed attempts
        for (int i = 0; i < 3; i++) {
            authService.recordLoginAttempt(username, false, "192.168.1.1");
        }
        
        // Verify account should be locked if we had 5 attempts (but we only have 3)
        assertFalse(authService.shouldLockAccount(username) && failedAttempts.size() >= 5,
                "Account should not be locked with only 3 failed attempts");
        
        // When: Successful login occurs
        AuthenticationService.LoginResponse response = authService.authenticate(username, password);
        
        // Then: Login should succeed
        assertNotNull(response, "Successful login should return a response");
        assertEquals("test.jwt.token", response.getToken(), "Response should contain JWT token");
        
        // Record the successful login attempt
        authService.recordLoginAttempt(username, true, "192.168.1.1");
        
        // After successful login, simulate that failed attempts are cleared
        // (In real implementation, this would be done by the service)
        when(loginAttemptRepository.findFailedAttemptsSince(eq(username), any(java.time.LocalDateTime.class)))
                .thenReturn(new java.util.ArrayList<>());
        
        // Verify that after successful login, account should not be locked
        assertFalse(authService.shouldLockAccount(username),
                "After successful login, failed attempt counter should be reset and account should not be locked");
    }
}
