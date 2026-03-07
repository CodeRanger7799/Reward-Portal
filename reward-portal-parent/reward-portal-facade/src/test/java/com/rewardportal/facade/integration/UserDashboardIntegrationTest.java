package com.rewardportal.facade.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardportal.api.model.LoginRequest;
import com.rewardportal.api.model.LoginResponse;
import com.rewardportal.api.model.UserInfoResponse;
import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.CategoryEntity;
import com.rewardportal.db.entity.ItemEntity;
import com.rewardportal.db.entity.RedemptionEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.BankSystemRepository;
import com.rewardportal.db.repository.CategoryRepository;
import com.rewardportal.db.repository.ItemRepository;
import com.rewardportal.db.repository.RedemptionRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for user dashboard flow.
 * Tests the complete user dashboard including user information and redemption history.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Validates Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 7.8
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserDashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankSystemRepository bankSystemRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private RedemptionRepository redemptionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String jwtToken;
    private UserEntity testUser;
    private BankSystemEntity testBankSystem;

    @BeforeEach
    void setUp() throws Exception {
        // Clean up database
        redemptionRepository.deleteAll();
        itemRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        bankSystemRepository.deleteAll();

        // Create test bank system
        testBankSystem = new BankSystemEntity();
        testBankSystem.setName("First National Bank");
        testBankSystem.setApiKey("test-api-key-12345");
        testBankSystem.setActive(true);
        testBankSystem = bankSystemRepository.save(testBankSystem);

        // Create test user with complete information
        testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setBankSystem(testBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(8500));
        testUser.setAccountLocked(false);
        testUser.setLastLoginAt(LocalDateTime.now().minusDays(1));
        testUser = userRepository.save(testUser);

        // Create category and items for redemptions
        CategoryEntity electronicsCategory = new CategoryEntity();
        electronicsCategory.setName("Electronics");
        electronicsCategory.setDescription("Electronic devices and gadgets");
        electronicsCategory.setDisplayOrder(1);
        electronicsCategory = categoryRepository.save(electronicsCategory);

        ItemEntity item1 = new ItemEntity();
        item1.setName("Wireless Headphones");
        item1.setDescription("Premium noise-cancelling headphones");
        item1.setImageUrl("https://example.com/images/headphones.jpg");
        item1.setPointsRequired(BigDecimal.valueOf(5000));
        item1.setAvailable(true);
        item1.setCategory(electronicsCategory);
        item1 = itemRepository.save(item1);

        ItemEntity item2 = new ItemEntity();
        item2.setName("Bluetooth Speaker");
        item2.setDescription("Portable wireless speaker");
        item2.setImageUrl("https://example.com/images/speaker.jpg");
        item2.setPointsRequired(BigDecimal.valueOf(3000));
        item2.setAvailable(true);
        item2.setCategory(electronicsCategory);
        item2 = itemRepository.save(item2);

        ItemEntity item3 = new ItemEntity();
        item3.setName("Smart Watch");
        item3.setDescription("Fitness tracking smartwatch");
        item3.setImageUrl("https://example.com/images/watch.jpg");
        item3.setPointsRequired(BigDecimal.valueOf(7000));
        item3.setAvailable(true);
        item3.setCategory(electronicsCategory);
        item3 = itemRepository.save(item3);

        // Create redemption history (save in chronological order, oldest first)
        // Oldest redemption
        RedemptionEntity redemption3 = new RedemptionEntity();
        redemption3.setUser(testUser);
        redemption3.setItem(item3);
        redemption3.setTransactionId("TXN20240113100000987654");
        redemption3.setPointsDeducted(BigDecimal.valueOf(7000));
        redemption3.setRedeemedAt(LocalDateTime.now().minusDays(2));
        redemptionRepository.save(redemption3);

        // Second most recent
        RedemptionEntity redemption2 = new RedemptionEntity();
        redemption2.setUser(testUser);
        redemption2.setItem(item2);
        redemption2.setTransactionId("TXN20240114120000123456");
        redemption2.setPointsDeducted(BigDecimal.valueOf(3000));
        redemption2.setRedeemedAt(LocalDateTime.now().minusDays(1));
        redemptionRepository.save(redemption2);

        // Most recent redemption
        RedemptionEntity redemption1 = new RedemptionEntity();
        redemption1.setUser(testUser);
        redemption1.setItem(item1);
        redemption1.setTransactionId("TXN20240115143022789456");
        redemption1.setPointsDeducted(BigDecimal.valueOf(5000));
        redemption1.setRedeemedAt(LocalDateTime.now().minusHours(1));
        redemptionRepository.save(redemption1);

        // Authenticate and get JWT token
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = loginResult.getResponse().getContentAsString();
        LoginResponse loginResponse = objectMapper.readValue(responseBody, LoginResponse.class);
        jwtToken = loginResponse.getToken();
    }

    /**
     * Test GET /api/users/me returns complete user information.
     * Validates Requirements: 7.1, 7.2, 7.3, 7.4
     */
    @Test
    void getUserInfo_returnsCompleteUserInformation() throws Exception {
        // Act & Assert
        MvcResult result = mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUser.getId()))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.rewardPoints").value(8500.00))
                .andExpect(jsonPath("$.accountLocked").value(false))
                .andExpect(jsonPath("$.lastLoginAt").exists())
                .andExpect(jsonPath("$.bankName").value("First National Bank"))
                .andReturn();

        // Verify response contains all required fields
        String responseBody = result.getResponse().getContentAsString();
        UserInfoResponse userInfo = objectMapper.readValue(responseBody, UserInfoResponse.class);
        assertThat(userInfo.getId()).isEqualTo(testUser.getId());
        assertThat(userInfo.getUsername()).isEqualTo("testuser");
        assertThat(userInfo.getRewardPoints()).isEqualTo(8500.00);
        assertThat(userInfo.getAccountLocked()).isFalse();
        assertThat(userInfo.getLastLoginAt()).isNotNull();
        assertThat(userInfo.getBankName()).isEqualTo("First National Bank");
    }

    /**
     * Test GET /api/users/me/redemptions returns paginated history.
     * Validates Requirements: 7.5, 7.6
     */
    @Test
    void getRedemptionHistory_returnsPaginatedHistory() throws Exception {
        // Act & Assert - Default pagination (page=0, size=10)
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    /**
     * Test GET /api/users/me/redemptions with pagination parameters.
     * Validates Requirements: 7.6, 7.7
     */
    @Test
    void getRedemptionHistory_withPaginationParameters_returnsCorrectPage() throws Exception {
        // Act & Assert - First page with size 2
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        // Act & Assert - Second page with size 2
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    /**
     * Test GET /api/users/me/redemptions returns redemptions ordered by redeemedAt desc.
     * Validates Requirements: 7.8
     */
    @Test
    void getRedemptionHistory_orderedByRedeemedAtDesc() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(3))
                // Most recent redemption first
                .andExpect(jsonPath("$.content[0].transactionId").value("TXN20240115143022789456"))
                .andExpect(jsonPath("$.content[0].itemName").value("Wireless Headphones"))
                .andExpect(jsonPath("$.content[0].pointsDeducted").value(5000.00))
                // Second most recent
                .andExpect(jsonPath("$.content[1].transactionId").value("TXN20240114120000123456"))
                .andExpect(jsonPath("$.content[1].itemName").value("Bluetooth Speaker"))
                .andExpect(jsonPath("$.content[1].pointsDeducted").value(3000.00))
                // Oldest redemption last
                .andExpect(jsonPath("$.content[2].transactionId").value("TXN20240113100000987654"))
                .andExpect(jsonPath("$.content[2].itemName").value("Smart Watch"))
                .andExpect(jsonPath("$.content[2].pointsDeducted").value(7000.00));
    }

    /**
     * Test GET /api/users/me requires authentication.
     * Validates Requirements: 7.1
     */
    @Test
    void getUserInfo_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/users/me/redemptions requires authentication.
     * Validates Requirements: 7.5
     */
    @Test
    void getRedemptionHistory_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me/redemptions"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/users/me with invalid JWT token returns 403.
     */
    @Test
    void getUserInfo_withInvalidToken_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/users/me/redemptions with invalid JWT token returns 403.
     */
    @Test
    void getRedemptionHistory_withInvalidToken_returns403() throws Exception {
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/users/me/redemptions with custom page size.
     * Validates Requirements: 7.6, 7.7
     */
    @Test
    void getRedemptionHistory_withCustomPageSize_returnsCorrectSize() throws Exception {
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    /**
     * Test GET /api/users/me/redemptions returns empty content for user with no redemptions.
     */
    @Test
    void getRedemptionHistory_withNoRedemptions_returnsEmptyContent() throws Exception {
        // Create a new user with no redemptions
        UserEntity newUser = new UserEntity();
        newUser.setUsername("newuser");
        newUser.setPasswordHash(passwordEncoder.encode("password123"));
        newUser.setBankSystem(testBankSystem);
        newUser.setRewardPoints(BigDecimal.valueOf(5000));
        newUser.setAccountLocked(false);
        newUser = userRepository.save(newUser);

        // Authenticate as new user
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("newuser");
        loginRequest.setPassword("password123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = loginResult.getResponse().getContentAsString();
        LoginResponse loginResponse = objectMapper.readValue(responseBody, LoginResponse.class);
        String newUserToken = loginResponse.getToken();

        // Act & Assert
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + newUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    /**
     * Test GET /api/users/me returns correct account locked status.
     * Validates Requirements: 7.3
     */
    @Test
    void getUserInfo_withLockedAccount_returnsLockedStatus() throws Exception {
        // Create locked user
        UserEntity lockedUser = new UserEntity();
        lockedUser.setUsername("lockeduser");
        lockedUser.setPasswordHash(passwordEncoder.encode("password123"));
        lockedUser.setBankSystem(testBankSystem);
        lockedUser.setRewardPoints(BigDecimal.valueOf(2000));
        lockedUser.setAccountLocked(true);
        lockedUser.setLockUntil(LocalDateTime.now().plusMinutes(30));
        lockedUser = userRepository.save(lockedUser);

        // Note: We cannot authenticate as locked user, so we'll update testUser to be locked
        testUser.setAccountLocked(true);
        testUser.setLockUntil(LocalDateTime.now().plusMinutes(30));
        userRepository.save(testUser);

        // Act & Assert - Use existing token (issued before lock)
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountLocked").value(true));
    }

    /**
     * Test GET /api/users/me/redemptions with large page number returns empty content.
     */
    @Test
    void getRedemptionHistory_withLargePageNumber_returnsEmptyContent() throws Exception {
        mockMvc.perform(get("/api/users/me/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("page", "100")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.page").value(100))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(1));
    }
}
