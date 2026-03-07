package com.rewardportal.facade.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardportal.api.model.PointsUpdateRequest;
import com.rewardportal.api.model.PointsUpdateResponse;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for bank integration flow.
 * Tests the complete bank system integration including API key authentication and points updates.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Note: Invalid API keys and inactive bank systems return 403 (Forbidden) rather than 401 (Unauthorized)
 * because Spring Security treats authentication failures as access denied when the filter chain completes.
 * 
 * Validates Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6, 8.7
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BankIntegrationTest {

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

    private BankSystemEntity activeBankSystem;
    private BankSystemEntity inactiveBankSystem;
    private UserEntity testUser;
    private String validApiKey;
    private String inactiveApiKey;

    @BeforeEach
    void setUp() {
        // Clean up database
        userRepository.deleteAll();
        bankSystemRepository.deleteAll();

        // Create active bank system
        activeBankSystem = new BankSystemEntity();
        activeBankSystem.setName("Active Bank");
        activeBankSystem.setApiKey("valid-api-key-12345");
        activeBankSystem.setActive(true);
        activeBankSystem = bankSystemRepository.save(activeBankSystem);
        validApiKey = activeBankSystem.getApiKey();

        // Create inactive bank system
        inactiveBankSystem = new BankSystemEntity();
        inactiveBankSystem.setName("Inactive Bank");
        inactiveBankSystem.setApiKey("inactive-api-key-67890");
        inactiveBankSystem.setActive(false);
        inactiveBankSystem = bankSystemRepository.save(inactiveBankSystem);
        inactiveApiKey = inactiveBankSystem.getApiKey();

        // Create test user
        testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setBankSystem(activeBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(5000));
        testUser.setAccountLocked(false);
        testUser = userRepository.save(testUser);
    }

    /**
     * Test POST /api/bank/points with valid API key updates points.
     * Validates Requirements: 8.1, 8.2, 8.3
     */
    @Test
    void updatePoints_withValidApiKey_updatesPoints() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUser.getId()))
                .andExpect(jsonPath("$.previousBalance").value(5000.00))
                .andExpect(jsonPath("$.pointsAdded").value(1000.00))
                .andExpect(jsonPath("$.newBalance").value(6000.00))
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();

        // Verify response
        String responseBody = result.getResponse().getContentAsString();
        PointsUpdateResponse response = objectMapper.readValue(responseBody, PointsUpdateResponse.class);
        assertThat(response.getUserId()).isEqualTo(testUser.getId());
        assertThat(response.getPreviousBalance()).isEqualTo(5000.00);
        assertThat(response.getPointsAdded()).isEqualTo(1000.00);
        assertThat(response.getNewBalance()).isEqualTo(6000.00);
        assertThat(response.getTimestamp()).isNotNull();

        // Verify database was updated
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(6000));
    }

    /**
     * Test POST /api/bank/points with invalid API key returns 403.
     * Validates Requirements: 8.2, 8.4
     */
    @Test
    void updatePoints_withInvalidApiKey_returns403() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey invalid-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        // Verify database was not updated
        UserEntity unchangedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(unchangedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    /**
     * Test POST /api/bank/points with negative points returns 400.
     * Validates Requirements: 8.5
     */
    @Test
    void updatePoints_withNegativePoints_returns400() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(-500.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        // Verify database was not updated
        UserEntity unchangedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(unchangedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    /**
     * Test POST /api/bank/points with non-existent user returns 404.
     * Validates Requirements: 8.6
     */
    @Test
    void updatePoints_withNonExistentUser_returns404() throws Exception {
        // Arrange
        Long nonExistentUserId = 99999L;
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(nonExistentUserId);
        request.setPoints(1000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test POST /api/bank/points validates bank system active status.
     * Validates Requirements: 8.7
     */
    @Test
    void updatePoints_withInactiveBankSystem_returns403() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        request.setBankSystemId(inactiveBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + inactiveApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        // Verify database was not updated
        UserEntity unchangedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(unchangedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    /**
     * Test POST /api/bank/points without Authorization header returns 403.
     */
    @Test
    void updatePoints_withoutAuthorizationHeader_returns403() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    /**
     * Test POST /api/bank/points with malformed Authorization header returns 403.
     */
    @Test
    void updatePoints_withMalformedAuthorizationHeader_returns403() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert - Missing "ApiKey" prefix
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    /**
     * Test POST /api/bank/points with zero points is allowed.
     */
    @Test
    void updatePoints_withZeroPoints_isAllowed() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(0.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.previousBalance").value(5000.00))
                .andExpect(jsonPath("$.pointsAdded").value(0.00))
                .andExpect(jsonPath("$.newBalance").value(5000.00));
    }

    /**
     * Test POST /api/bank/points with large points value.
     */
    @Test
    void updatePoints_withLargePointsValue_updatesCorrectly() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.previousBalance").value(5000.00))
                .andExpect(jsonPath("$.pointsAdded").value(1000000.00))
                .andExpect(jsonPath("$.newBalance").value(1005000.00));

        // Verify database was updated
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(1005000));
    }

    /**
     * Test POST /api/bank/points with missing required fields returns 400.
     */
    @Test
    void updatePoints_withMissingUserId_returns400() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        // Missing userId
        request.setPoints(1000.0);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test POST /api/bank/points with missing points field returns 400.
     */
    @Test
    void updatePoints_withMissingPoints_returns400() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        // Missing points
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test POST /api/bank/points with missing bankSystemId returns 400.
     */
    @Test
    void updatePoints_withMissingBankSystemId_returns400() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        // Missing bankSystemId

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test POST /api/bank/points with non-existent bank system returns 404.
     */
    @Test
    void updatePoints_withNonExistentBankSystem_returns404() throws Exception {
        // Arrange
        Long nonExistentBankSystemId = 99999L;
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(1000.0);
        request.setBankSystemId(nonExistentBankSystemId);

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test POST /api/bank/points with decimal points value.
     */
    @Test
    void updatePoints_withDecimalPoints_updatesCorrectly() throws Exception {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(testUser.getId());
        request.setPoints(123.45);
        request.setBankSystemId(activeBankSystem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/bank/points")
                        .header("Authorization", "ApiKey " + validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.previousBalance").value(5000.00))
                .andExpect(jsonPath("$.pointsAdded").value(123.45))
                .andExpect(jsonPath("$.newBalance").value(5123.45));

        // Verify database was updated
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(5123.45));
    }
}
