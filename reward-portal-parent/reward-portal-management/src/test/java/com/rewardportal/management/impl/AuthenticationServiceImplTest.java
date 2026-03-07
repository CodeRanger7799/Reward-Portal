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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthenticationServiceImpl.
 * Tests authentication, account lockout, and login attempt tracking.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private LoginAttemptRepository loginAttemptRepository;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @Mock
    private BCryptPasswordEncoder passwordEncoder;
    
    @Mock
    private UserMapper userMapper;
    
    private AuthenticationServiceImpl authenticationService;
    
    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationServiceImpl(
                userRepository,
                loginAttemptRepository,
                jwtTokenProvider,
                passwordEncoder,
                userMapper
        );
    }
    
    @Test
    void authenticate_WithValidCredentials_ReturnsLoginResponse() {
        // Arrange
        String username = "testuser";
        String password = "password123";
        String hashedPassword = "$2a$10$hashedpassword";
        Long userId = 1L;
        String token = "jwt.token.here";
        long expiresIn = 1800L;
        
        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setUsername(username);
        userEntity.setPasswordHash(hashedPassword);
        userEntity.setAccountLocked(false);
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userId);
        userDTO.setUsername(username);
        userDTO.setAccountLocked(false);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userMapper.toDTO(userEntity)).thenReturn(userDTO);
        when(passwordEncoder.matches(password, hashedPassword)).thenReturn(true);
        when(jwtTokenProvider.generateToken(userId, username)).thenReturn(token);
        when(jwtTokenProvider.getExpirationTime()).thenReturn(expiresIn);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        // Act
        AuthenticationService.LoginResponse response = authenticationService.authenticate(username, password);
        
        // Assert
        assertNotNull(response);
        assertEquals(token, response.getToken());
        assertEquals(userId, response.getUserId());
        assertEquals(username, response.getUsername());
        assertEquals(expiresIn, response.getExpiresIn());
        
        verify(userRepository).save(any(UserEntity.class));
    }
    
    @Test
    void authenticate_WithInvalidUsername_ThrowsBadCredentialsException() {
        // Arrange
        String username = "nonexistent";
        String password = "password123";
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            authenticationService.authenticate(username, password);
        });
    }
    
    @Test
    void authenticate_WithInvalidPassword_ThrowsBadCredentialsException() {
        // Arrange
        String username = "testuser";
        String password = "wrongpassword";
        String hashedPassword = "$2a$10$hashedpassword";
        
        UserEntity userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setUsername(username);
        userEntity.setPasswordHash(hashedPassword);
        userEntity.setAccountLocked(false);
        
        UserDTO userDTO = new UserDTO();
        userDTO.setAccountLocked(false);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userMapper.toDTO(userEntity)).thenReturn(userDTO);
        when(passwordEncoder.matches(password, hashedPassword)).thenReturn(false);
        
        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            authenticationService.authenticate(username, password);
        });
    }
    
    @Test
    void authenticate_WithLockedAccount_ThrowsAccountLockedException() {
        // Arrange
        String username = "testuser";
        String password = "password123";
        Long userId = 1L;
        
        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setUsername(username);
        userEntity.setAccountLocked(true);
        userEntity.setLockUntil(LocalDateTime.now().plusMinutes(30));
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userId);
        userDTO.setUsername(username);
        userDTO.setAccountLocked(true);
        userDTO.setLockUntil(LocalDateTime.now().plusMinutes(30));
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userMapper.toDTO(userEntity)).thenReturn(userDTO);
        
        // Act & Assert
        assertThrows(AccountLockedException.class, () -> {
            authenticationService.authenticate(username, password);
        });
    }
    
    @Test
    void recordLoginAttempt_SavesAttemptToDatabase() {
        // Arrange
        String username = "testuser";
        boolean success = true;
        String ipAddress = "192.168.1.1";
        
        when(loginAttemptRepository.save(any(LoginAttemptEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        authenticationService.recordLoginAttempt(username, success, ipAddress);
        
        // Assert
        verify(loginAttemptRepository).save(any(LoginAttemptEntity.class));
    }
    
    @Test
    void shouldLockAccount_WithFiveFailedAttempts_ReturnsTrue() {
        // Arrange
        String username = "testuser";
        List<LoginAttemptEntity> failedAttempts = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            failedAttempts.add(new LoginAttemptEntity());
        }
        
        when(loginAttemptRepository.findFailedAttemptsSince(eq(username), any(LocalDateTime.class)))
                .thenReturn(failedAttempts);
        
        // Act
        boolean result = authenticationService.shouldLockAccount(username);
        
        // Assert
        assertTrue(result);
    }
    
    @Test
    void shouldLockAccount_WithFewerThanFiveFailedAttempts_ReturnsFalse() {
        // Arrange
        String username = "testuser";
        List<LoginAttemptEntity> failedAttempts = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            failedAttempts.add(new LoginAttemptEntity());
        }
        
        when(loginAttemptRepository.findFailedAttemptsSince(eq(username), any(LocalDateTime.class)))
                .thenReturn(failedAttempts);
        
        // Act
        boolean result = authenticationService.shouldLockAccount(username);
        
        // Assert
        assertFalse(result);
    }
    
    @Test
    void lockAccount_SetsAccountLockedAndLockUntil() {
        // Arrange
        Long userId = 1L;
        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setAccountLocked(false);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        // Act
        authenticationService.lockAccount(userId);
        
        // Assert
        verify(userRepository).save(argThat(user -> 
            user.getAccountLocked() && user.getLockUntil() != null
        ));
    }
    
    @Test
    void isAccountLocked_WithLockedAccountAndFutureLockUntil_ReturnsTrue() {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setAccountLocked(true);
        userDTO.setLockUntil(LocalDateTime.now().plusMinutes(30));
        
        // Act
        boolean result = authenticationService.isAccountLocked(userDTO);
        
        // Assert
        assertTrue(result);
    }
    
    @Test
    void isAccountLocked_WithLockedAccountAndPastLockUntil_ReturnsFalse() {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setAccountLocked(true);
        userDTO.setLockUntil(LocalDateTime.now().minusMinutes(1));
        
        // Act
        boolean result = authenticationService.isAccountLocked(userDTO);
        
        // Assert
        assertFalse(result);
    }
    
    @Test
    void isAccountLocked_WithUnlockedAccount_ReturnsFalse() {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setAccountLocked(false);
        
        // Act
        boolean result = authenticationService.isAccountLocked(userDTO);
        
        // Assert
        assertFalse(result);
    }
}
