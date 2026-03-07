package com.rewardportal.db.repository;

import com.rewardportal.db.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for RedemptionRepository.
 * Tests custom query methods with H2 in-memory database.
 */
@DataJpaTest
@ActiveProfiles("test")
class RedemptionRepositoryTest {

    @Autowired
    private RedemptionRepository redemptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BankSystemRepository bankSystemRepository;

    private UserEntity testUser;
    private ItemEntity testItem;

    @BeforeEach
    void setUp() {
        // Create test bank system
        BankSystemEntity bankSystem = new BankSystemEntity();
        bankSystem.setName("Test Bank");
        bankSystem.setApiKey("test-api-key");
        bankSystem.setActive(true);
        bankSystem.setCreatedAt(LocalDateTime.now());
        bankSystem = bankSystemRepository.save(bankSystem);

        // Create test user
        testUser = new UserEntity();
        testUser.setUsername("test.user");
        testUser.setPasswordHash("password");
        testUser.setBankSystem(bankSystem);
        testUser.setRewardPoints(new BigDecimal("10000.00"));
        testUser.setAccountLocked(false);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser = userRepository.save(testUser);

        // Create test category
        CategoryEntity category = new CategoryEntity();
        category.setName("Electronics");
        category.setDescription("Electronic devices");
        category.setDisplayOrder(1);
        category = categoryRepository.save(category);

        // Create test item
        testItem = new ItemEntity();
        testItem.setName("Laptop");
        testItem.setDescription("High-end laptop");
        testItem.setImageUrl("https://example.com/laptop.jpg");
        testItem.setCategory(category);
        testItem.setPointsRequired(new BigDecimal("5000.00"));
        testItem.setAvailable(true);
        testItem.setCreatedAt(LocalDateTime.now());
        testItem = itemRepository.save(testItem);
    }

    @Test
    void findByUserIdOrderByRedeemedAtDesc_WithMultipleRedemptions_ReturnsOrderedByDateDesc() throws InterruptedException {
        // Given: Multiple redemptions for a user at different times
        RedemptionEntity redemption1 = createRedemption(testUser, testItem, "TXN001");
        Thread.sleep(10); // Small delay to ensure different timestamps
        RedemptionEntity redemption2 = createRedemption(testUser, testItem, "TXN002");
        Thread.sleep(10);
        RedemptionEntity redemption3 = createRedemption(testUser, testItem, "TXN003");

        Pageable pageable = PageRequest.of(0, 10);

        // When: Finding redemptions by user ID
        Page<RedemptionEntity> result = redemptionRepository.findByUserIdOrderByRedeemedAtDesc(testUser.getId(), pageable);

        // Then: Redemptions are returned in descending order by redeemed date
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getContent().get(0).getTransactionId()).isEqualTo("TXN003"); // Most recent
        assertThat(result.getContent().get(1).getTransactionId()).isEqualTo("TXN002");
        assertThat(result.getContent().get(2).getTransactionId()).isEqualTo("TXN001"); // Oldest
    }

    @Test
    void findByUserIdOrderByRedeemedAtDesc_WithPagination_ReturnsCorrectPage() throws InterruptedException {
        // Given: 15 redemptions for a user
        for (int i = 1; i <= 15; i++) {
            createRedemption(testUser, testItem, "TXN" + String.format("%03d", i));
            if (i < 15) Thread.sleep(5); // Small delay between redemptions
        }

        // When: Requesting page 0 with size 10
        Pageable pageable = PageRequest.of(0, 10);
        Page<RedemptionEntity> result = redemptionRepository.findByUserIdOrderByRedeemedAtDesc(testUser.getId(), pageable);

        // Then: First page contains 10 most recent redemptions
        assertThat(result.getContent()).hasSize(10);
        assertThat(result.getTotalElements()).isEqualTo(15);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getNumber()).isEqualTo(0);
        assertThat(result.getContent().get(0).getTransactionId()).isEqualTo("TXN015"); // Most recent
    }

    @Test
    void findByUserIdOrderByRedeemedAtDesc_WithSecondPage_ReturnsRemainingItems() throws InterruptedException {
        // Given: 15 redemptions for a user
        for (int i = 1; i <= 15; i++) {
            createRedemption(testUser, testItem, "TXN" + String.format("%03d", i));
            if (i < 15) Thread.sleep(5); // Small delay between redemptions
        }

        // When: Requesting page 1 with size 10
        Pageable pageable = PageRequest.of(1, 10);
        Page<RedemptionEntity> result = redemptionRepository.findByUserIdOrderByRedeemedAtDesc(testUser.getId(), pageable);

        // Then: Second page contains remaining 5 redemptions
        assertThat(result.getContent()).hasSize(5);
        assertThat(result.getTotalElements()).isEqualTo(15);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTransactionId()).isEqualTo("TXN005");
        assertThat(result.getContent().get(4).getTransactionId()).isEqualTo("TXN001"); // Oldest
    }

    @Test
    void findByUserIdOrderByRedeemedAtDesc_WithNoRedemptions_ReturnsEmptyPage() {
        // Given: No redemptions for user

        Pageable pageable = PageRequest.of(0, 10);

        // When: Finding redemptions by user ID
        Page<RedemptionEntity> result = redemptionRepository.findByUserIdOrderByRedeemedAtDesc(testUser.getId(), pageable);

        // Then: Empty page is returned
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getTotalPages()).isEqualTo(0);
    }

    @Test
    void findByUserIdOrderByRedeemedAtDesc_WithDifferentUsers_ReturnsOnlyUserRedemptions() {
        // Given: Redemptions for multiple users
        UserEntity otherUser = new UserEntity();
        otherUser.setUsername("other.user");
        otherUser.setPasswordHash("password");
        otherUser.setBankSystem(testUser.getBankSystem());
        otherUser.setRewardPoints(new BigDecimal("5000.00"));
        otherUser.setAccountLocked(false);
        otherUser.setCreatedAt(LocalDateTime.now());
        otherUser = userRepository.save(otherUser);

        RedemptionEntity testUserRedemption = createRedemption(testUser, testItem, "TXN001");
        RedemptionEntity otherUserRedemption = createRedemption(otherUser, testItem, "TXN002");

        Pageable pageable = PageRequest.of(0, 10);

        // When: Finding redemptions for test user
        Page<RedemptionEntity> result = redemptionRepository.findByUserIdOrderByRedeemedAtDesc(testUser.getId(), pageable);

        // Then: Only test user's redemptions are returned
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTransactionId()).isEqualTo("TXN001");
        assertThat(result.getContent().get(0).getUser().getId()).isEqualTo(testUser.getId());
    }

    @Test
    void existsByTransactionId_WithExistingTransaction_ReturnsTrue() {
        // Given: A redemption with a specific transaction ID
        createRedemption(testUser, testItem, "TXN123456");

        // When: Checking if transaction ID exists
        boolean exists = redemptionRepository.existsByTransactionId("TXN123456");

        // Then: Returns true
        assertThat(exists).isTrue();
    }

    @Test
    void existsByTransactionId_WithNonExistentTransaction_ReturnsFalse() {
        // Given: No redemption with the transaction ID

        // When: Checking if transaction ID exists
        boolean exists = redemptionRepository.existsByTransactionId("TXN999999");

        // Then: Returns false
        assertThat(exists).isFalse();
    }

    @Test
    void existsByTransactionId_WithMultipleTransactions_ReturnsCorrectResult() {
        // Given: Multiple redemptions with different transaction IDs
        createRedemption(testUser, testItem, "TXN001");
        createRedemption(testUser, testItem, "TXN002");

        // When: Checking for existing and non-existing transaction IDs
        boolean exists1 = redemptionRepository.existsByTransactionId("TXN001");
        boolean exists2 = redemptionRepository.existsByTransactionId("TXN002");
        boolean exists3 = redemptionRepository.existsByTransactionId("TXN003");

        // Then: Returns correct results
        assertThat(exists1).isTrue();
        assertThat(exists2).isTrue();
        assertThat(exists3).isFalse();
    }

    @Test
    void save_WithNewRedemption_PersistsRedemption() {
        // Given: A new redemption
        RedemptionEntity redemption = new RedemptionEntity();
        redemption.setUser(testUser);
        redemption.setItem(testItem);
        redemption.setTransactionId("TXN_NEW");
        redemption.setPointsDeducted(new BigDecimal("5000.00"));

        // When: Saving the redemption
        RedemptionEntity savedRedemption = redemptionRepository.save(redemption);

        // Then: Redemption is persisted with generated ID
        assertThat(savedRedemption.getId()).isNotNull();
        assertThat(savedRedemption.getTransactionId()).isEqualTo("TXN_NEW");
        assertThat(savedRedemption.getPointsDeducted()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(savedRedemption.getRedeemedAt()).isNotNull();
    }

    /**
     * Helper method to create and save a test redemption entity.
     */
    private RedemptionEntity createRedemption(UserEntity user, ItemEntity item, String transactionId) {
        RedemptionEntity redemption = new RedemptionEntity();
        redemption.setUser(user);
        redemption.setItem(item);
        redemption.setTransactionId(transactionId);
        redemption.setPointsDeducted(item.getPointsRequired());
        return redemptionRepository.save(redemption);
    }
}
