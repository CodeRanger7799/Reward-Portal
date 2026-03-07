package com.rewardportal.facade.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardportal.api.model.LoginRequest;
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

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for CORS (Cross-Origin Resource Sharing) configuration.
 * Tests that CORS headers are properly configured for allowed origins, methods, and headers.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Validates Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CorsIntegrationTest {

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
    private String jwtToken;

    @BeforeEach
    void setUp() throws Exception {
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

        // Login to get JWT token for authenticated requests
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        jwtToken = objectMapper.readTree(response).get("token").asText();
    }

    /**
     * Test CORS headers for allowed origin http://localhost:3000.
     * Validates Requirements: 11.1, 11.2
     */
    @Test
    void corsHeaders_forAllowedOrigin_arePresent() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Origin", "http://localhost:3000")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    /**
     * Test CORS headers include allowed methods.
     * Validates Requirements: 11.3
     */
    @Test
    void corsPreflightRequest_includesAllowedMethods() throws Exception {
        mockMvc.perform(options("/api/categories")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Methods"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    /**
     * Test CORS headers include allowed headers (Content-Type, Authorization).
     * Validates Requirements: 11.4
     */
    @Test
    void corsPreflightRequest_includesAllowedHeaders() throws Exception {
        mockMvc.perform(options("/api/categories")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type, Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Headers"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    /**
     * Test CORS preflight OPTIONS request returns 200 OK.
     * Validates Requirements: 11.6
     */
    @Test
    void corsPreflightRequest_returns200Ok() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    /**
     * Test CORS headers include exposed headers (Authorization).
     * Validates Requirements: 11.5
     */
    @Test
    void corsHeaders_includeExposedHeaders() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .header("Origin", "http://localhost:3000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest() {{
                            setUsername("testuser");
                            setPassword("password123");
                        }})))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().exists("Access-Control-Expose-Headers"));
    }

    /**
     * Test CORS preflight for POST request to /api/redemptions.
     * Validates Requirements: 11.3, 11.4, 11.6
     */
    @Test
    void corsPreflightRequest_forRedemptionEndpoint_returns200Ok() throws Exception {
        mockMvc.perform(options("/api/redemptions")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type, Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().exists("Access-Control-Allow-Methods"))
                .andExpect(header().exists("Access-Control-Allow-Headers"));
    }

    /**
     * Test CORS preflight for DELETE request.
     * Validates Requirements: 11.3, 11.6
     */
    @Test
    void corsPreflightRequest_forDeleteMethod_returns200Ok() throws Exception {
        mockMvc.perform(options("/api/users/me")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "DELETE")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().exists("Access-Control-Allow-Methods"));
    }

    /**
     * Test CORS preflight for PUT request.
     * Validates Requirements: 11.3, 11.6
     */
    @Test
    void corsPreflightRequest_forPutMethod_returns200Ok() throws Exception {
        mockMvc.perform(options("/api/users/me")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "PUT")
                        .header("Access-Control-Request-Headers", "Content-Type, Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().exists("Access-Control-Allow-Methods"))
                .andExpect(header().exists("Access-Control-Allow-Headers"));
    }

    /**
     * Test CORS headers are present for authenticated GET request.
     * Validates Requirements: 11.1, 11.2
     */
    @Test
    void corsHeaders_forAuthenticatedGetRequest_arePresent() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header("Origin", "http://localhost:3000")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    /**
     * Test CORS headers are present for POST request to redemptions.
     * Validates Requirements: 11.1, 11.2
     */
    @Test
    void corsHeaders_forPostRequest_arePresent() throws Exception {
        mockMvc.perform(post("/api/redemptions")
                        .header("Origin", "http://localhost:3000")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\": 999}")) // Non-existent item, but we're testing CORS headers
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    /**
     * Test CORS credentials support is enabled.
     * Validates Requirements: 11.2
     */
    @Test
    void corsHeaders_allowCredentials_isTrue() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Origin", "http://localhost:3000")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }
}
