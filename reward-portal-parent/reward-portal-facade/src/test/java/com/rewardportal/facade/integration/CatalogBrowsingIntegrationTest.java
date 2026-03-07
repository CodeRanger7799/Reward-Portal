package com.rewardportal.facade.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardportal.api.model.LoginRequest;
import com.rewardportal.api.model.LoginResponse;
import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.CategoryEntity;
import com.rewardportal.db.entity.ItemEntity;
import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.db.repository.BankSystemRepository;
import com.rewardportal.db.repository.CategoryRepository;
import com.rewardportal.db.repository.ItemRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for catalog browsing flow.
 * Tests the complete catalog browsing process including categories, items, and authentication.
 * Uses H2 in-memory database and MockMvc for end-to-end testing.
 * 
 * Validates Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 5.8, 5.9
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogBrowsingIntegrationTest {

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
    private PasswordEncoder passwordEncoder;

    private String jwtToken;
    private CategoryEntity electronicsCategory;
    private CategoryEntity travelCategory;
    private ItemEntity availableItem;
    private ItemEntity unavailableItem;

    @BeforeEach
    void setUp() throws Exception {
        // Clean up database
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

        // Create test user
        UserEntity testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setBankSystem(testBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(10000));
        testUser.setAccountLocked(false);
        testUser = userRepository.save(testUser);

        // Create categories with different display orders
        electronicsCategory = new CategoryEntity();
        electronicsCategory.setName("Electronics");
        electronicsCategory.setDescription("Electronic devices and gadgets");
        electronicsCategory.setDisplayOrder(1);
        electronicsCategory = categoryRepository.save(electronicsCategory);

        travelCategory = new CategoryEntity();
        travelCategory.setName("Travel");
        travelCategory.setDescription("Travel and vacation packages");
        travelCategory.setDisplayOrder(2);
        travelCategory = categoryRepository.save(travelCategory);

        // Create available item
        availableItem = new ItemEntity();
        availableItem.setName("Wireless Headphones");
        availableItem.setDescription("Premium noise-cancelling headphones");
        availableItem.setImageUrl("https://example.com/images/headphones.jpg");
        availableItem.setPointsRequired(BigDecimal.valueOf(5000));
        availableItem.setAvailable(true);
        availableItem.setCategory(electronicsCategory);
        availableItem = itemRepository.save(availableItem);

        // Create unavailable item (should not appear in results)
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
     * Test GET /api/categories returns ordered categories.
     * Validates Requirements: 5.1, 5.4
     */
    @Test
    void getCategories_returnsOrderedCategories() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Electronics"))
                .andExpect(jsonPath("$[0].displayOrder").value(1))
                .andExpect(jsonPath("$[1].name").value("Travel"))
                .andExpect(jsonPath("$[1].displayOrder").value(2));
    }

    /**
     * Test GET /api/categories/{categoryId}/items returns available items only.
     * Validates Requirements: 5.2, 5.5, 5.6
     */
    @Test
    void getItemsByCategory_returnsAvailableItemsOnly() throws Exception {
        mockMvc.perform(get("/api/categories/" + electronicsCategory.getId() + "/items")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(availableItem.getId()))
                .andExpect(jsonPath("$[0].name").value("Wireless Headphones"))
                .andExpect(jsonPath("$[0].description").value("Premium noise-cancelling headphones"))
                .andExpect(jsonPath("$[0].imageUrl").value("https://example.com/images/headphones.jpg"))
                .andExpect(jsonPath("$[0].pointsRequired").value(5000.00))
                .andExpect(jsonPath("$[0].category.id").value(electronicsCategory.getId()))
                .andExpect(jsonPath("$[0].category.name").value("Electronics"));
    }

    /**
     * Test GET /api/items/{itemId} returns item details.
     * Validates Requirements: 5.3, 5.6
     */
    @Test
    void getItemById_returnsItemDetails() throws Exception {
        mockMvc.perform(get("/api/items/" + availableItem.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(availableItem.getId()))
                .andExpect(jsonPath("$.name").value("Wireless Headphones"))
                .andExpect(jsonPath("$.description").value("Premium noise-cancelling headphones"))
                .andExpect(jsonPath("$.imageUrl").value("https://example.com/images/headphones.jpg"))
                .andExpect(jsonPath("$.pointsRequired").value(5000.00))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.category.id").value(electronicsCategory.getId()))
                .andExpect(jsonPath("$.category.name").value("Electronics"))
                .andExpect(jsonPath("$.category.description").value("Electronic devices and gadgets"));
    }

    /**
     * Test GET /api/categories requires authentication.
     * Validates Requirements: 5.9
     */
    @Test
    void getCategories_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/categories/{categoryId}/items requires authentication.
     * Validates Requirements: 5.9
     */
    @Test
    void getItemsByCategory_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/categories/" + electronicsCategory.getId() + "/items"))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/items/{itemId} requires authentication.
     * Validates Requirements: 5.9
     */
    @Test
    void getItemById_withoutAuthentication_returns403() throws Exception {
        mockMvc.perform(get("/api/items/" + availableItem.getId()))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/categories/{categoryId}/items with invalid category ID returns 404.
     * Validates Requirements: 5.7
     */
    @Test
    void getItemsByCategory_withInvalidCategoryId_returns404() throws Exception {
        mockMvc.perform(get("/api/categories/99999/items")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test GET /api/items/{itemId} with invalid item ID returns 404.
     * Validates Requirements: 5.8
     */
    @Test
    void getItemById_withInvalidItemId_returns404() throws Exception {
        mockMvc.perform(get("/api/items/99999")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test GET /api/categories with expired JWT token returns 403.
     * Validates Requirements: 5.9
     */
    @Test
    void getCategories_withExpiredToken_returns403() throws Exception {
        String expiredToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyLCJleHAiOjE1MTYyMzkwMjJ9.4Adcj0u6gqXN0vVKYvRzZ0qQjU0Qz0Z0Z0Z0Z0Z0Z0Z";
        
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isForbidden());
    }

    /**
     * Test GET /api/categories with invalid JWT token returns 403.
     * Validates Requirements: 5.9
     */
    @Test
    void getCategories_withInvalidToken_returns403() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());
    }
}
