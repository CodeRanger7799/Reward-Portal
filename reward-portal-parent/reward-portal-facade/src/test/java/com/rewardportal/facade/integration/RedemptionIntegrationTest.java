package com.rewardportal.facade.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardportal.api.model.LoginRequest;
import com.rewardportal.api.model.LoginResponse;
import com.rewardportal.api.model.RedemptionRequest;
import com.rewardportal.api.model.RedemptionResponse;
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
import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for redemption flow.
 * Tests the complete redemption process including points validation, transaction atomicity,
 * and transaction ID generation.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Validates Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 6.9
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RedemptionIntegrationTest {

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
    private ItemEntity availableItem;
    private ItemEntity expensiveItem;
    private ItemEntity unavailableItem;

    // Transaction ID format: "TXN" + YYYYMMDDHHmmssSSS + random digits
    private static final Pattern TRANSACTION_ID_PATTERN = Pattern.compile("^TXN\\d{17}\\d{3}$");

    @BeforeEach
    void setUp() throws Exception {
        // Clean up database
        redemptionRepository.deleteAll();
        itemRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        bankSystemRepository.deleteAll();

        // Create test bank system
        BankSystemEntity testBankSystem = new BankSystemEntity();
        testBankSystem.setName("Test Bank");
        testBankSystem.setApiKey("test-api-key-12345");
        testBankSystem.setActive(true);
        testBankSystem = bankSystemRepository.save(testBankSystem);

        // Create test user with 10000 points
        testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setBankSystem(testBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(10000));
        testUser.setAccountLocked(false);
        testUser = userRepository.save(testUser);

        // Create category
        CategoryEntity electronicsCategory = new CategoryEntity();
        electronicsCategory.setName("Electronics");
        electronicsCategory.setDescription("Electronic devices and gadgets");
        electronicsCategory.setDisplayOrder(1);
        electronicsCategory = categoryRepository.save(electronicsCategory);

        // Create available item (5000 points)
        availableItem = new ItemEntity();
        availableItem.setName("Wireless Headphones");
        availableItem.setDescription("Premium noise-cancelling headphones");
        availableItem.setImageUrl("https://example.com/images/headphones.jpg");
        availableItem.setPointsRequired(BigDecimal.valueOf(5000));
        availableItem.setAvailable(true);
        availableItem.setCategory(electronicsCategory);
        availableItem = itemRepository.save(availableItem);

        // Create expensive item (15000 points - more than user has)
        expensiveItem = new ItemEntity();
        expensiveItem.setName("Laptop");
        expensiveItem.setDescription("High-end gaming laptop");
        expensiveItem.setImageUrl("https://example.com/images/laptop.jpg");
        expensiveItem.setPointsRequired(BigDecimal.valueOf(15000));
        expensiveItem.setAvailable(true);
        expensiveItem.setCategory(electronicsCategory);
        expensiveItem = itemRepository.save(expensiveItem);

        // Create unavailable item
        unavailableItem = new ItemEntity();
        unavailableItem.setName("Out of Stock Item");
        unavailableItem.setDescription("This item is not available");
        unavailableItem.setImageUrl("https://example.com/images/unavailable.jpg");
        unavailableItem.setPointsRequired(BigDecimal.valueOf(3000));
        unavailableItem.setAvailable(false);
        unavailableItem.setCategory(electronicsCategory);
        unavailableItem = itemRepository.save(unavailableItem);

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
     * Test POST /api/redemptions with sufficient points returns 201.
     * Validates Requirements: 6.1, 6.2, 6.4, 6.5, 6.6
     */
    @Test
    void redeemItem_withSufficientPoints_returns201() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(availableItem.getId());

        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.transactionId").exists())
                .andExpect(jsonPath("$.itemId").value(availableItem.getId()))
                .andExpect(jsonPath("$.itemName").value("Wireless Headphones"))
                .andExpect(jsonPath("$.pointsDeducted").value(5000.00))
                .andExpect(jsonPath("$.redeemedAt").exists())
                .andExpect(jsonPath("$.remainingPoints").value(5000.00)) // 10000 - 5000
                .andReturn();

        // Verify response
        String responseBody = result.getResponse().getContentAsString();
        RedemptionResponse redemptionResponse = objectMapper.readValue(responseBody, RedemptionResponse.class);
        assertThat(redemptionResponse.getTransactionId()).isNotEmpty();
        assertThat(redemptionResponse.getRedeemedAt()).isNotNull();

        // Verify points were deducted from user
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(5000));

        // Verify redemption record was created
        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).hasSize(1);
        assertThat(redemptions.get(0).getUser().getId()).isEqualTo(testUser.getId());
        assertThat(redemptions.get(0).getItem().getId()).isEqualTo(availableItem.getId());
        assertThat(redemptions.get(0).getPointsDeducted()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    /**
     * Test POST /api/redemptions with insufficient points returns 400.
     * Validates Requirements: 6.3
     */
    @Test
    void redeemItem_withInsufficientPoints_returns400() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(expensiveItem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Insufficient points")));

        // Verify user balance was not modified
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(10000));

        // Verify no redemption record was created
        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).isEmpty();
    }

    /**
     * Test POST /api/redemptions with invalid item returns 404.
     * Validates Requirements: 6.1
     */
    @Test
    void redeemItem_withInvalidItem_returns404() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(99999L);

        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());

        // Verify user balance was not modified
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(10000));

        // Verify no redemption record was created
        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).isEmpty();
    }

    /**
     * Test POST /api/redemptions with unavailable item returns 404.
     * Validates Requirements: 6.1
     */
    @Test
    void redeemItem_withUnavailableItem_returns404() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(unavailableItem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("not available")));

        // Verify user balance was not modified
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(10000));

        // Verify no redemption record was created
        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).isEmpty();
    }

    /**
     * Test transaction ID format and uniqueness.
     * Validates Requirements: 6.7
     */
    @Test
    void redeemItem_transactionIdFormat_isCorrect() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(availableItem.getId());

        // Act - First redemption
        MvcResult result1 = mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody1 = result1.getResponse().getContentAsString();
        RedemptionResponse redemptionResponse1 = objectMapper.readValue(responseBody1, RedemptionResponse.class);

        // Verify transaction ID format: "TXN" + YYYYMMDDHHmmssSSS + random digits
        assertThat(redemptionResponse1.getTransactionId()).matches(TRANSACTION_ID_PATTERN);
        assertThat(redemptionResponse1.getTransactionId()).startsWith("TXN");
        assertThat(redemptionResponse1.getTransactionId()).hasSize(23); // TXN(3) + timestamp(17) + random(3)

        // Create another item for second redemption
        CategoryEntity category = categoryRepository.findAll().get(0);
        ItemEntity anotherItem = new ItemEntity();
        anotherItem.setName("Mouse");
        anotherItem.setDescription("Wireless mouse");
        anotherItem.setImageUrl("https://example.com/images/mouse.jpg");
        anotherItem.setPointsRequired(BigDecimal.valueOf(2000));
        anotherItem.setAvailable(true);
        anotherItem.setCategory(category);
        anotherItem = itemRepository.save(anotherItem);

        // Act - Second redemption
        RedemptionRequest redemptionRequest2 = new RedemptionRequest();
        redemptionRequest2.setItemId(anotherItem.getId());

        MvcResult result2 = mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest2)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody2 = result2.getResponse().getContentAsString();
        RedemptionResponse redemptionResponse2 = objectMapper.readValue(responseBody2, RedemptionResponse.class);

        // Verify second transaction ID format
        assertThat(redemptionResponse2.getTransactionId()).matches(TRANSACTION_ID_PATTERN);

        // Verify uniqueness
        assertThat(redemptionResponse1.getTransactionId()).isNotEqualTo(redemptionResponse2.getTransactionId());
    }

    /**
     * Test transaction atomicity - verify all changes are committed together.
     * Validates Requirements: 6.8, 6.9
     */
    @Test
    void redeemItem_transactionAtomicity_allChangesCommitted() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(availableItem.getId());

        // Get initial state
        BigDecimal initialBalance = testUser.getRewardPoints();
        long initialRedemptionCount = redemptionRepository.count();

        // Act
        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isCreated());

        // Assert - Verify all changes were committed atomically
        // 1. User points were deducted
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        BigDecimal expectedBalance = initialBalance.subtract(availableItem.getPointsRequired());
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(expectedBalance);

        // 2. Redemption record was created
        long finalRedemptionCount = redemptionRepository.count();
        assertThat(finalRedemptionCount).isEqualTo(initialRedemptionCount + 1);

        // 3. Redemption record has correct data
        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).hasSize(1);
        RedemptionEntity redemption = redemptions.get(0);
        assertThat(redemption.getUser().getId()).isEqualTo(testUser.getId());
        assertThat(redemption.getItem().getId()).isEqualTo(availableItem.getId());
        assertThat(redemption.getPointsDeducted()).isEqualByComparingTo(availableItem.getPointsRequired());
        assertThat(redemption.getTransactionId()).isNotNull();
        assertThat(redemption.getRedeemedAt()).isNotNull();
    }

    /**
     * Test redemption requires authentication.
     * Validates Requirements: 6.10
     */
    @Test
    void redeemItem_withoutAuthentication_returns403() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(availableItem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isForbidden());

        // Verify no changes were made
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(10000));

        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).isEmpty();
    }

    /**
     * Test redemption with invalid JWT token returns 403.
     * Validates Requirements: 6.10
     */
    @Test
    void redeemItem_withInvalidToken_returns403() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(availableItem.getId());

        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isForbidden());

        // Verify no changes were made
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(10000));

        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).isEmpty();
    }

    /**
     * Test redemption with null item ID returns 400.
     */
    @Test
    void redeemItem_withNullItemId_returns400() throws Exception {
        // Arrange
        RedemptionRequest redemptionRequest = new RedemptionRequest();
        redemptionRequest.setItemId(null);

        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test multiple redemptions deduct points correctly.
     * Validates Requirements: 6.4, 6.5
     */
    @Test
    void redeemItem_multipleRedemptions_deductPointsCorrectly() throws Exception {
        // Create two affordable items
        CategoryEntity category = categoryRepository.findAll().get(0);
        
        ItemEntity item1 = new ItemEntity();
        item1.setName("Item 1");
        item1.setDescription("First item");
        item1.setImageUrl("https://example.com/images/item1.jpg");
        item1.setPointsRequired(BigDecimal.valueOf(3000));
        item1.setAvailable(true);
        item1.setCategory(category);
        item1 = itemRepository.save(item1);

        ItemEntity item2 = new ItemEntity();
        item2.setName("Item 2");
        item2.setDescription("Second item");
        item2.setImageUrl("https://example.com/images/item2.jpg");
        item2.setPointsRequired(BigDecimal.valueOf(4000));
        item2.setAvailable(true);
        item2.setCategory(category);
        item2 = itemRepository.save(item2);

        // Redeem first item
        RedemptionRequest redemptionRequest1 = new RedemptionRequest();
        redemptionRequest1.setItemId(item1.getId());

        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.remainingPoints").value(7000.00)); // 10000 - 3000

        // Redeem second item
        RedemptionRequest redemptionRequest2 = new RedemptionRequest();
        redemptionRequest2.setItemId(item2.getId());

        mockMvc.perform(post("/api/redemptions")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(redemptionRequest2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.remainingPoints").value(3000.00)); // 7000 - 4000

        // Verify final balance
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(3000));

        // Verify two redemption records were created
        List<RedemptionEntity> redemptions = redemptionRepository.findAll();
        assertThat(redemptions).hasSize(2);
    }
}
