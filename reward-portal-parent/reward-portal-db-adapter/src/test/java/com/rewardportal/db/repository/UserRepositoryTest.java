package com.rewardportal.db.repository;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.db.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for UserRepository.
 * Tests custom query methods with H2 in-memory database.
 */
@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankSystemRepository bankSystemRepository;

    private BankSystemEntity testBankSystem;

    @BeforeEach
    void setUp() {
        // Create a test bank system
        testBankSystem = new BankSystemEntity();
        testBankSystem.setName("Test Bank");
        testBankSystem.setApiKey("test-api-key-123");
        testBankSystem.setActive(true);
        testBankSystem.setCreatedAt(LocalDateTime.now());
        testBankSystem = bankSystemRepository.save(testBankSystem);
    }

    @Test
    void findByUsername_WithExistingUser_ReturnsUser() {
        // Given: A user exists in the database
        UserEntity user = createTestUser("john.doe", "password123");
        userRepository.save(user);

        // When: Finding user by username
        Optional<UserEntity> result = userRepository.findByUsername("john.doe");

        // Then: User is found
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("john.doe");
        assertThat(result.get().getRewardPoints()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    void findByUsername_WithNonExistingUser_ReturnsEmpty() {
        // Given: No user with the username exists

        // When: Finding user by username
        Optional<UserEntity> result = userRepository.findByUsername("nonexistent.user");

        // Then: Empty optional is returned
        assertThat(result).isEmpty();
    }

    @Test
    void findByUsername_WithMultipleUsers_ReturnsCorrectUser() {
        // Given: Multiple users exist
        UserEntity user1 = createTestUser("user1", "password1");
        UserEntity user2 = createTestUser("user2", "password2");
        UserEntity user3 = createTestUser("user3", "password3");
        userRepository.save(user1);
        userRepository.save(user2);
        userRepository.save(user3);

        // When: Finding specific user by username
        Optional<UserEntity> result = userRepository.findByUsername("user2");

        // Then: Correct user is returned
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("user2");
    }

    @Test
    void findByUsernameWithBank_WithExistingUser_ReturnsUserWithBankSystem() {
        // Given: A user exists with a bank system
        UserEntity user = createTestUser("jane.doe", "password456");
        userRepository.save(user);

        // When: Finding user with bank system eagerly loaded
        Optional<UserEntity> result = userRepository.findByUsernameWithBank("jane.doe");

        // Then: User is found with bank system loaded
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("jane.doe");
        assertThat(result.get().getBankSystem()).isNotNull();
        assertThat(result.get().getBankSystem().getName()).isEqualTo("Test Bank");
        assertThat(result.get().getBankSystem().getApiKey()).isEqualTo("test-api-key-123");
    }

    @Test
    void findByUsernameWithBank_WithNonExistingUser_ReturnsEmpty() {
        // Given: No user with the username exists

        // When: Finding user with bank system
        Optional<UserEntity> result = userRepository.findByUsernameWithBank("nonexistent.user");

        // Then: Empty optional is returned
        assertThat(result).isEmpty();
    }

    @Test
    void save_WithNewUser_PersistsUser() {
        // Given: A new user
        UserEntity user = createTestUser("new.user", "newpassword");

        // When: Saving the user
        UserEntity savedUser = userRepository.save(user);

        // Then: User is persisted with generated ID
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("new.user");
    }

    @Test
    void save_WithLockedAccount_PersistsLockStatus() {
        // Given: A user with locked account
        UserEntity user = createTestUser("locked.user", "password");
        user.setAccountLocked(true);
        user.setLockUntil(LocalDateTime.now().plusMinutes(30));

        // When: Saving the user
        UserEntity savedUser = userRepository.save(user);

        // Then: Lock status is persisted
        assertThat(savedUser.getAccountLocked()).isTrue();
        assertThat(savedUser.getLockUntil()).isNotNull();
    }

    /**
     * Helper method to create a test user entity.
     */
    private UserEntity createTestUser(String username, String password) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPasswordHash(password);
        user.setBankSystem(testBankSystem);
        user.setRewardPoints(new BigDecimal("1000.00"));
        user.setAccountLocked(false);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
}
