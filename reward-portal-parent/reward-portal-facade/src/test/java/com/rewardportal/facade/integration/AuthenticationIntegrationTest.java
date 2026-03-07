package com.rewardportal.facade.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardportal.api.model.LoginRequest;
import com.rewardportal.api.model.LoginResponse;
import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.BankSystemRepository;
import com.rewardportal.db.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for authentication flow.
 * Tests the complete authentication process including login, account lockout, and JWT token handling.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Validates Requirements: 3.2, 3.3, 3.4, 3.7, 3.8
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankSystemRepository bankSystemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private BankSystemEntity testBankSystem;
    private UserEntity testUser;
    private UserEntity lockedUser;

    @BeforeEach
    void setUp() {
        // Clean up database
        userRepository.deleteAll();
        bankSystemRepository.deleteAll();

        // Create test bank system
        testBankSystem = new BankSystemEntity();
        testBankSystem.setName("Test Bank");
        testBankSystem.setApiKey("test-api-key-12345");
        testBankSystem.setActive(true);
        testBankSystem = bankSystemRepository.save(testBankSystem);

        // Create test user with valid credentials
        testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setBankSystem(testBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(10000));
        testUser.setAccountLocked(false);
        testUser = userRepository.save(testUser);

        // Create locked user
        lockedUser = new UserEntity();
        lockedUser.setUsername("lockeduser");
        lockedUser.setPasswordHash(passwordEncoder.encode("password123"));
        lockedUser.setBankSystem(testBankSystem);
        lockedUser.setRewardPoints(BigDecimal.valueOf(5000));
        lockedUser.setAccountLocked(true);
        lockedUser.setLockUntil(LocalDateTime.now().plusMinutes(30));
        lockedUser = userRepository.save(lockedUser);
    }

    /**
     * Test POST /api/auth/login with valid credentials returns JWT token.
     * Validates Requirements: 3.2, 3.3, 3.8
     */
    @Test
    void login_withValidCredentials_returnsJwtToken() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.userId").value(testUser.getId()))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.expiresIn").value(1800)) // 30 minutes in seconds
                .andReturn();

        // Verify token is not empty
        String responseBody = result.getResponse().getContentAsString();
        LoginResponse loginResponse = objectMapper.readValue(responseBody, LoginResponse.class);
        assertThat(loginResponse.getToken()).isNotEmpty();
        assertThat(loginResponse.getToken()).startsWith("eyJ"); // JWT tokens start with eyJ
    }

    /**
     * Test POST /api/auth/login with invalid credentials returns 401.
     * Validates Requirements: 3.4
     */
    @Test
    void login_withInvalidCredentials_returns401() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("wrongpassword");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test POST /api/auth/login with non-existent user returns 401.
     * Validates Requirements: 3.4
     */
    @Test
    void login_withNonExistentUser_returns401() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("nonexistent");
        loginRequest.setPassword("password123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test POST /api/auth/login with locked account returns 403.
     * Validates Requirements: 3.4
     */
    @Test
    void login_withLockedAccount_returns403() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("lockeduser");
        loginRequest.setPassword("password123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Account is locked due to multiple failed login attempts. Please try again later."));
    }

    /**
     * Test JWT token expiration is set to 30 minutes.
     * Validates Requirements: 3.7, 3.8
     */
    @Test
    void login_jwtTokenExpiration_is30Minutes() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value(1800)); // 30 minutes = 1800 seconds
    }

    /**
     * Test login with empty username returns 400.
     */
    @Test
    void login_withEmptyUsername_returns400() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("");
        loginRequest.setPassword("password123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test login with empty password returns 400.
     */
    @Test
    void login_withEmptyPassword_returns400() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test login with null request body returns 400.
     */
    @Test
    void login_withNullRequestBody_returns400() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
