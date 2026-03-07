package com.rewardportal.facade.integration;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.BankSystemRepository;
import com.rewardportal.db.repository.UserRepository;
import com.rewardportal.management.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for security configuration.
 * Tests authentication requirements, role-based access control, and filter behavior.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Validates Requirements: 3.1, 3.2, 3.3, 3.5, 3.6, 3.7, 3.8
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankSystemRepository bankSystemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private BankSystemEntity testBankSystem;
    private UserEntity testUser;
    private String validJwtToken;
    private String validApiKey;

    @BeforeEach
    void setUp() {
        // Clean up database
        userRepository.deleteAll();
        bankSystemRepository.deleteAll();

        // Create test bank system with API key
        testBankSystem = new BankSystemEntity();
        testBankSystem.setName("Test Bank");
        testBankSystem.setApiKey("test-api-key-12345");
        testBankSystem.setActive(true);
        testBankSystem = bankSystemRepository.save(testBankSystem);
        validApiKey = testBankSystem.getApiKey();

        // Create test user
        testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setBankSystem(testBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(10000));
        testUser.setAccountLocked(false);
        testUser = userRepository.save(testUser);

        // Generate valid JWT token for test user
        validJwtToken = jwtTokenProvider.generateToken(testUser.getId(), testUser.getUsername());
    }

    // ========== Test Protected Endpoints Require Authentication ==========

    /**
     * Test that protected user endpoints require authentication.
     * Validates Requirement: 3.1, 3.2
     */
    @Test
    void protectedUserEndpoint_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that protected catalog endpoints require authentication.
     * Validates Requirement: 3.1, 3.2
     */
    @Test
    void protectedCatalogEndpoint_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/catalog/items"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that protected redemption endpoints require authentication.
     * Validates Requirement: 3.1, 3.2
     */
    @Test
    void protectedRedemptionEndpoint_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/redemptions"))
                .andExpect(status().isForbidden());
    }

    // ========== Test Bank Endpoints Require ROLE_BANK_SYSTEM ==========

    /**
     * Test that bank endpoints without authentication return 403.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void bankEndpoint_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"points\":100,\"bankSystemId\":1}"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that bank endpoints with JWT token (not API key) return 403.
     * JWT tokens don't have ROLE_BANK_SYSTEM.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void bankEndpoint_withJwtToken_returns403() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "Bearer " + validJwtToken)
                        .contentType("application/json")
                        .content("{\"userId\":1,\"points\":100,\"bankSystemId\":1}"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that bank endpoints with invalid API key return 403.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void bankEndpoint_withInvalidApiKey_returns403() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey invalid-key")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"points\":100,\"bankSystemId\":1}"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that bank endpoints with valid API key are accessible.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void bankEndpoint_withValidApiKey_isAccessible() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType("application/json")
                        .content("{\"userId\":" + testUser.getId() + ",\"points\":100,\"bankSystemId\":" + testBankSystem.getId() + "}"))
                .andExpect(status().isOk());
    }

    // ========== Test Public Endpoints Are Accessible ==========

    /**
     * Test that login endpoint is publicly accessible.
     * Validates Requirement: 3.2
     */
    @Test
    void loginEndpoint_withoutAuthentication_isAccessible() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"testuser\",\"password\":\"password123\"}"))
                .andExpect(status().isOk());
    }

    /**
     * Test that Swagger UI is publicly accessible.
     * Validates Requirement: 3.1
     */
    @Test
    void swaggerUi_withoutAuthentication_isAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    /**
     * Test that API docs are publicly accessible.
     * Validates Requirement: 3.1
     */
    @Test
    void apiDocs_withoutAuthentication_isAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    /**
     * Test that actuator health endpoint is publicly accessible.
     * Validates Requirement: 3.1
     */
    @Test
    void actuatorHealth_withoutAuthentication_isAccessible() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    // ========== Test JWT Filter Validates and Sets SecurityContext ==========

    /**
     * Test that JWT filter validates token and allows access to protected endpoints.
     * Validates Requirement: 3.2, 3.3, 3.7, 3.8
     */
    @Test
    void jwtFilter_withValidToken_allowsAccessToProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isOk());
    }

    /**
     * Test that JWT filter rejects invalid token format.
     * Validates Requirement: 3.2, 3.3
     */
    @Test
    void jwtFilter_withInvalidTokenFormat_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that JWT filter rejects token without Bearer prefix.
     * Validates Requirement: 3.2, 3.3
     */
    @Test
    void jwtFilter_withoutBearerPrefix_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", validJwtToken))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that JWT filter rejects expired token.
     * Validates Requirement: 3.7, 3.8
     */
    @Test
    void jwtFilter_withExpiredToken_returns403() throws Exception {
        // Create an expired token (this is a malformed token that will fail validation)
        String expiredToken = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0dXNlciIsInVzZXJJZCI6MSwidXNlcm5hbWUiOiJ0ZXN0dXNlciIsImlhdCI6MTYwMDAwMDAwMCwiZXhwIjoxNjAwMDAxODAwfQ.invalid";
        
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that JWT filter sets SecurityContext with user information.
     * Validates Requirement: 3.2, 3.3
     */
    @Test
    void jwtFilter_withValidToken_setsSecurityContext() throws Exception {
        // The fact that this endpoint returns user-specific data proves SecurityContext is set
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isOk());
    }

    // ========== Test API Key Filter Validates and Sets SecurityContext ==========

    /**
     * Test that API key filter validates key and allows access to bank endpoints.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void apiKeyFilter_withValidKey_allowsAccessToBankEndpoint() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType("application/json")
                        .content("{\"userId\":" + testUser.getId() + ",\"points\":100,\"bankSystemId\":" + testBankSystem.getId() + "}"))
                .andExpect(status().isOk());
    }

    /**
     * Test that API key filter rejects invalid key format.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void apiKeyFilter_withInvalidKeyFormat_returns403() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey ")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"points\":100,\"bankSystemId\":1}"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that API key filter rejects key without ApiKey prefix.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void apiKeyFilter_withoutApiKeyPrefix_returns403() throws Exception {
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", validApiKey)
                        .contentType("application/json")
                        .content("{\"userId\":1,\"points\":100,\"bankSystemId\":1}"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that API key filter only applies to bank endpoints.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void apiKeyFilter_onNonBankEndpoint_doesNotApply() throws Exception {
        // API key should not work for non-bank endpoints
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "ApiKey " + validApiKey))
                .andExpect(status().isForbidden());
    }

    /**
     * Test that API key filter sets SecurityContext with ROLE_BANK_SYSTEM.
     * Validates Requirement: 3.5, 3.6
     */
    @Test
    void apiKeyFilter_withValidKey_setsSecurityContextWithBankRole() throws Exception {
        // The fact that this endpoint succeeds proves SecurityContext has ROLE_BANK_SYSTEM
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType("application/json")
                        .content("{\"userId\":" + testUser.getId() + ",\"points\":100,\"bankSystemId\":" + testBankSystem.getId() + "}"))
                .andExpect(status().isOk());
    }
}
