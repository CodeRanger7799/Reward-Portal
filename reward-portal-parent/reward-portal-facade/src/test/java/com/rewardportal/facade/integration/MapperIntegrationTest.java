package com.rewardportal.facade.integration;

import com.rewardportal.api.model.*;
import com.rewardportal.db.entity.*;
import com.rewardportal.db.repository.*;
import com.rewardportal.facade.mapper.BankApiMapper;
import com.rewardportal.facade.mapper.RedemptionApiMapper;
import com.rewardportal.facade.mapper.UserApiMapper;
import com.rewardportal.management.mapper.*;
import com.rewardportal.model.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for MapStruct mapper conversions.
 * Tests all mapper conversions across facade and management layers.
 * Uses Spring Boot context to ensure MapStruct-generated implementations are available.
 * 
 * Validates Requirements: 2.3
 */
@SpringBootTest
@ActiveProfiles("test")
class MapperIntegrationTest {

    // Facade layer mappers (API ↔ DTO)
    @Autowired
    private UserApiMapper userApiMapper;

    @Autowired
    private RedemptionApiMapper redemptionApiMapper;

    @Autowired
    private BankApiMapper bankApiMapper;

    // Management layer mappers (DTO ↔ Entity)
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private RedemptionMapper redemptionMapper;

    @Autowired
    private BankSystemMapper bankSystemMapper;

    // Repositories for database operations
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private RedemptionRepository redemptionRepository;

    @Autowired
    private BankSystemRepository bankSystemRepository;

    private BankSystemEntity testBankSystem;
    private CategoryEntity testCategory;
    private ItemEntity testItem;
    private UserEntity testUser;
    private RedemptionEntity testRedemption;

    @BeforeEach
    void setUp() {
        // Clean up database
        redemptionRepository.deleteAll();
        itemRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        bankSystemRepository.deleteAll();

        // Create test bank system
        testBankSystem = new BankSystemEntity();
        testBankSystem.setName("Test Bank");
        testBankSystem.setApiKey("test-api-key-12345");
        testBankSystem.setActive(true);
        testBankSystem = bankSystemRepository.save(testBankSystem);

        // Create test category
        testCategory = new CategoryEntity();
        testCategory.setName("Electronics");
        testCategory.setDescription("Electronic devices and gadgets");
        testCategory.setDisplayOrder(1);
        testCategory = categoryRepository.save(testCategory);

        // Create test item
        testItem = new ItemEntity();
        testItem.setCategory(testCategory);
        testItem.setName("Wireless Headphones");
        testItem.setDescription("Premium noise-cancelling headphones");
        testItem.setImageUrl("https://example.com/headphones.jpg");
        testItem.setPointsRequired(BigDecimal.valueOf(5000));
        testItem.setAvailable(true);
        testItem = itemRepository.save(testItem);

        // Create test user
        testUser = new UserEntity();
        testUser.setUsername("testuser");
        testUser.setPasswordHash("$2a$10$hashedpassword");
        testUser.setBankSystem(testBankSystem);
        testUser.setRewardPoints(BigDecimal.valueOf(10000));
        testUser.setAccountLocked(false);
        testUser.setLastLoginAt(LocalDateTime.now().minusDays(1));
        testUser = userRepository.save(testUser);

        // Create test redemption
        testRedemption = new RedemptionEntity();
        testRedemption.setUser(testUser);
        testRedemption.setItem(testItem);
        testRedemption.setTransactionId("TXN20240115143022789456");
        testRedemption.setPointsDeducted(BigDecimal.valueOf(5000));
        testRedemption = redemptionRepository.save(testRedemption);
    }

    /**
     * Test UserApiMapper: UserDTO to UserInfoResponse API model conversion.
     * Validates all fields are correctly mapped including nested bank system.
     */
    @Test
    void userApiMapper_toApiModel_mapsAllFieldsCorrectly() {
        // Arrange
        BankSystemDTO bankSystemDTO = BankSystemDTO.builder()
                .id(1L)
                .name("Test Bank")
                .apiKey("test-key")
                .active(true)
                .build();

        UserDTO userDTO = UserDTO.builder()
                .id(1L)
                .username("testuser")
                .rewardPoints(BigDecimal.valueOf(10000))
                .accountLocked(false)
                .lastLoginAt(LocalDateTime.of(2024, 1, 15, 10, 30))
                .bankSystem(bankSystemDTO)
                .build();

        // Act
        UserInfoResponse response = userApiMapper.toApiModel(userDTO);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getRewardPoints()).isEqualTo(10000.0);
        assertThat(response.getAccountLocked()).isFalse();
        assertThat(response.getLastLoginAt()).isNotNull();
        assertThat(response.getBankName()).isEqualTo("Test Bank");
    }

    /**
     * Test UserApiMapper: Page of RedemptionDTOs to RedemptionHistoryResponse conversion.
     * Validates pagination metadata and content mapping.
     */
    @Test
    void userApiMapper_toRedemptionHistoryResponse_mapsPaginationCorrectly() {
        // Arrange
        CategoryDTO categoryDTO = CategoryDTO.builder()
                .id(1L)
                .name("Electronics")
                .build();

        ItemDTO itemDTO = ItemDTO.builder()
                .id(1L)
                .name("Wireless Headphones")
                .category(categoryDTO)
                .build();

        UserDTO userDTO = UserDTO.builder()
                .id(1L)
                .username("testuser")
                .build();

        RedemptionDTO redemptionDTO = RedemptionDTO.builder()
                .id(1L)
                .transactionId("TXN20240115143022789456")
                .item(itemDTO)
                .user(userDTO)
                .pointsDeducted(BigDecimal.valueOf(5000))
                .redeemedAt(LocalDateTime.of(2024, 1, 15, 14, 30))
                .build();

        List<RedemptionDTO> content = List.of(redemptionDTO);
        Page<RedemptionDTO> page = new PageImpl<>(content, PageRequest.of(0, 10), 1);

        // Act
        RedemptionHistoryResponse response = userApiMapper.toRedemptionHistoryResponse(page);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getPage()).isEqualTo(0);
        assertThat(response.getSize()).isEqualTo(10);
        assertThat(response.getTotalElements()).isEqualTo(1L);
        assertThat(response.getTotalPages()).isEqualTo(1);
        assertThat(response.getContent()).hasSize(1);
        
        RedemptionHistoryItem item = response.getContent().get(0);
        assertThat(item.getId()).isEqualTo(1L);
        assertThat(item.getTransactionId()).isEqualTo("TXN20240115143022789456");
        assertThat(item.getItemName()).isEqualTo("Wireless Headphones");
        assertThat(item.getPointsDeducted()).isEqualTo(5000.0);
        assertThat(item.getRedeemedAt()).isNotNull();
    }

    /**
     * Test RedemptionApiMapper: RedemptionRequest to RedemptionDTO conversion.
     * Validates only itemId is mapped, other fields are ignored.
     */
    @Test
    void redemptionApiMapper_toDTO_mapsItemIdOnly() {
        // Arrange
        RedemptionRequest request = new RedemptionRequest();
        request.setItemId(123L);

        // Act
        RedemptionDTO dto = redemptionApiMapper.toDTO(request);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getItem()).isNotNull();
        assertThat(dto.getItem().getId()).isEqualTo(123L);
        assertThat(dto.getId()).isNull();
        assertThat(dto.getUser()).isNull();
        assertThat(dto.getTransactionId()).isNull();
    }

    /**
     * Test RedemptionApiMapper: RedemptionDTO to RedemptionResponse conversion.
     * Validates all fields including remaining points are correctly mapped.
     */
    @Test
    void redemptionApiMapper_toApiModel_mapsAllFieldsCorrectly() {
        // Arrange
        CategoryDTO categoryDTO = CategoryDTO.builder()
                .id(1L)
                .name("Electronics")
                .build();

        ItemDTO itemDTO = ItemDTO.builder()
                .id(1L)
                .name("Wireless Headphones")
                .category(categoryDTO)
                .pointsRequired(BigDecimal.valueOf(5000))
                .build();

        RedemptionDTO redemptionDTO = RedemptionDTO.builder()
                .id(1L)
                .transactionId("TXN20240115143022789456")
                .item(itemDTO)
                .pointsDeducted(BigDecimal.valueOf(5000))
                .redeemedAt(LocalDateTime.of(2024, 1, 15, 14, 30))
                .build();

        BigDecimal remainingPoints = BigDecimal.valueOf(5000);

        // Act
        RedemptionResponse response = redemptionApiMapper.toApiModel(redemptionDTO, remainingPoints);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTransactionId()).isEqualTo("TXN20240115143022789456");
        assertThat(response.getItemId()).isEqualTo(1L);
        assertThat(response.getItemName()).isEqualTo("Wireless Headphones");
        assertThat(response.getPointsDeducted()).isEqualTo(5000.0);
        assertThat(response.getRemainingPoints()).isEqualTo(5000.0);
        assertThat(response.getRedeemedAt()).isNotNull();
    }

    /**
     * Test BankApiMapper: PointsUpdateRequest to UserDTO conversion.
     * Validates minimal field mapping for bank integration.
     */
    @Test
    void bankApiMapper_toDTO_mapsRequestFieldsCorrectly() {
        // Arrange
        PointsUpdateRequest request = new PointsUpdateRequest();
        request.setUserId(1L);
        request.setPoints(1000.0);
        request.setBankSystemId(1L);

        // Act
        UserDTO dto = bankApiMapper.toDTO(request);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(1000.0));
        assertThat(dto.getBankSystem()).isNotNull();
        assertThat(dto.getBankSystem().getId()).isEqualTo(1L);
    }

    /**
     * Test BankApiMapper: Points update result to PointsUpdateResponse conversion.
     * Validates all response fields are correctly mapped.
     */
    @Test
    void bankApiMapper_toApiModel_mapsResponseFieldsCorrectly() {
        // Arrange
        Long userId = 1L;
        BigDecimal previousBalance = BigDecimal.valueOf(10000);
        BigDecimal pointsAdded = BigDecimal.valueOf(1000);
        BigDecimal newBalance = BigDecimal.valueOf(11000);
        LocalDateTime timestamp = LocalDateTime.of(2024, 1, 15, 14, 30);

        // Act
        PointsUpdateResponse response = bankApiMapper.toApiModel(
                userId, previousBalance, pointsAdded, newBalance, timestamp
        );

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getPreviousBalance()).isEqualTo(10000.0);
        assertThat(response.getPointsAdded()).isEqualTo(1000.0);
        assertThat(response.getNewBalance()).isEqualTo(11000.0);
        assertThat(response.getTimestamp()).isNotNull();
    }

    /**
     * Test UserMapper: Entity to DTO conversion.
     * Validates all user fields including nested bank system are mapped.
     */
    @Test
    void userMapper_toDTO_mapsEntityToDTOCorrectly() {
        // Act
        UserDTO dto = userMapper.toDTO(testUser);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(testUser.getId());
        assertThat(dto.getUsername()).isEqualTo("testuser");
        assertThat(dto.getPasswordHash()).isEqualTo("$2a$10$hashedpassword");
        assertThat(dto.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(10000));
        assertThat(dto.getAccountLocked()).isFalse();
        assertThat(dto.getBankSystem()).isNotNull();
        assertThat(dto.getBankSystem().getName()).isEqualTo("Test Bank");
    }

    /**
     * Test UserMapper: DTO to Entity conversion.
     * Validates bidirectional mapping works correctly.
     */
    @Test
    void userMapper_toEntity_mapsDTOToEntityCorrectly() {
        // Arrange
        BankSystemDTO bankSystemDTO = BankSystemDTO.builder()
                .id(testBankSystem.getId())
                .name("Test Bank")
                .apiKey("test-api-key-12345")
                .active(true)
                .build();

        UserDTO dto = UserDTO.builder()
                .id(1L)
                .username("newuser")
                .passwordHash("$2a$10$newhash")
                .bankSystem(bankSystemDTO)
                .rewardPoints(BigDecimal.valueOf(5000))
                .accountLocked(false)
                .build();

        // Act
        UserEntity entity = userMapper.toEntity(dto);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getUsername()).isEqualTo("newuser");
        assertThat(entity.getPasswordHash()).isEqualTo("$2a$10$newhash");
        assertThat(entity.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(5000));
        assertThat(entity.getAccountLocked()).isFalse();
        assertThat(entity.getBankSystem()).isNotNull();
        assertThat(entity.getBankSystem().getName()).isEqualTo("Test Bank");
    }

    /**
     * Test UserMapper: Partial update from DTO to Entity.
     * Validates null values are ignored during update.
     */
    @Test
    void userMapper_updateEntityFromDTO_ignoresNullValues() {
        // Arrange
        UserDTO updateDTO = UserDTO.builder()
                .rewardPoints(BigDecimal.valueOf(15000))
                .lastLoginAt(LocalDateTime.now())
                .build();

        String originalUsername = testUser.getUsername();
        String originalPasswordHash = testUser.getPasswordHash();

        // Act
        userMapper.updateEntityFromDTO(updateDTO, testUser);

        // Assert
        assertThat(testUser.getUsername()).isEqualTo(originalUsername); // Not updated
        assertThat(testUser.getPasswordHash()).isEqualTo(originalPasswordHash); // Not updated
        assertThat(testUser.getRewardPoints()).isEqualByComparingTo(BigDecimal.valueOf(15000)); // Updated
        assertThat(testUser.getLastLoginAt()).isNotNull(); // Updated
    }

    /**
     * Test CategoryMapper: Entity to DTO conversion.
     * Validates all category fields are mapped.
     */
    @Test
    void categoryMapper_toDTO_mapsEntityToDTOCorrectly() {
        // Act
        CategoryDTO dto = categoryMapper.toDTO(testCategory);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(testCategory.getId());
        assertThat(dto.getName()).isEqualTo("Electronics");
        assertThat(dto.getDescription()).isEqualTo("Electronic devices and gadgets");
        assertThat(dto.getDisplayOrder()).isEqualTo(1);
    }

    /**
     * Test CategoryMapper: DTO to Entity conversion.
     * Validates bidirectional mapping works correctly.
     */
    @Test
    void categoryMapper_toEntity_mapsDTOToEntityCorrectly() {
        // Arrange
        CategoryDTO dto = CategoryDTO.builder()
                .id(1L)
                .name("Home & Garden")
                .description("Home improvement and garden items")
                .displayOrder(2)
                .build();

        // Act
        CategoryEntity entity = categoryMapper.toEntity(dto);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getName()).isEqualTo("Home & Garden");
        assertThat(entity.getDescription()).isEqualTo("Home improvement and garden items");
        assertThat(entity.getDisplayOrder()).isEqualTo(2);
    }

    /**
     * Test ItemMapper: Entity to DTO conversion with nested category.
     * Validates nested object mapping works correctly.
     */
    @Test
    void itemMapper_toDTO_mapsEntityWithNestedCategoryCorrectly() {
        // Act
        ItemDTO dto = itemMapper.toDTO(testItem);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(testItem.getId());
        assertThat(dto.getName()).isEqualTo("Wireless Headphones");
        assertThat(dto.getDescription()).isEqualTo("Premium noise-cancelling headphones");
        assertThat(dto.getImageUrl()).isEqualTo("https://example.com/headphones.jpg");
        assertThat(dto.getPointsRequired()).isEqualByComparingTo(BigDecimal.valueOf(5000));
        assertThat(dto.getAvailable()).isTrue();
        
        // Verify nested category mapping
        assertThat(dto.getCategory()).isNotNull();
        assertThat(dto.getCategory().getId()).isEqualTo(testCategory.getId());
        assertThat(dto.getCategory().getName()).isEqualTo("Electronics");
        assertThat(dto.getCategory().getDescription()).isEqualTo("Electronic devices and gadgets");
    }

    /**
     * Test ItemMapper: DTO to Entity conversion with nested category.
     * Validates bidirectional nested mapping works correctly.
     */
    @Test
    void itemMapper_toEntity_mapsDTOWithNestedCategoryCorrectly() {
        // Arrange
        CategoryDTO categoryDTO = CategoryDTO.builder()
                .id(testCategory.getId())
                .name("Electronics")
                .description("Electronic devices and gadgets")
                .displayOrder(1)
                .build();

        ItemDTO dto = ItemDTO.builder()
                .id(1L)
                .category(categoryDTO)
                .name("Smart Watch")
                .description("Fitness tracking smart watch")
                .imageUrl("https://example.com/watch.jpg")
                .pointsRequired(BigDecimal.valueOf(3000))
                .available(true)
                .build();

        // Act
        ItemEntity entity = itemMapper.toEntity(dto);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getName()).isEqualTo("Smart Watch");
        assertThat(entity.getDescription()).isEqualTo("Fitness tracking smart watch");
        assertThat(entity.getImageUrl()).isEqualTo("https://example.com/watch.jpg");
        assertThat(entity.getPointsRequired()).isEqualByComparingTo(BigDecimal.valueOf(3000));
        assertThat(entity.getAvailable()).isTrue();
        
        // Verify nested category mapping
        assertThat(entity.getCategory()).isNotNull();
        assertThat(entity.getCategory().getName()).isEqualTo("Electronics");
        assertThat(entity.getCategory().getDescription()).isEqualTo("Electronic devices and gadgets");
    }

    /**
     * Test RedemptionMapper: Entity to DTO conversion with nested user and item.
     * Validates complex nested object mapping works correctly.
     */
    @Test
    void redemptionMapper_toDTO_mapsEntityWithNestedObjectsCorrectly() {
        // Act
        RedemptionDTO dto = redemptionMapper.toDTO(testRedemption);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(testRedemption.getId());
        assertThat(dto.getTransactionId()).isEqualTo("TXN20240115143022789456");
        assertThat(dto.getPointsDeducted()).isEqualByComparingTo(BigDecimal.valueOf(5000));
        assertThat(dto.getRedeemedAt()).isNotNull();
        
        // Verify nested user mapping
        assertThat(dto.getUser()).isNotNull();
        assertThat(dto.getUser().getId()).isEqualTo(testUser.getId());
        assertThat(dto.getUser().getUsername()).isEqualTo("testuser");
        
        // Verify nested item mapping
        assertThat(dto.getItem()).isNotNull();
        assertThat(dto.getItem().getId()).isEqualTo(testItem.getId());
        assertThat(dto.getItem().getName()).isEqualTo("Wireless Headphones");
        
        // Verify nested category within item
        assertThat(dto.getItem().getCategory()).isNotNull();
        assertThat(dto.getItem().getCategory().getName()).isEqualTo("Electronics");
    }

    /**
     * Test RedemptionMapper: DTO to Entity conversion with nested objects.
     * Validates bidirectional complex nested mapping works correctly.
     */
    @Test
    void redemptionMapper_toEntity_mapsDTOWithNestedObjectsCorrectly() {
        // Arrange
        BankSystemDTO bankSystemDTO = BankSystemDTO.builder()
                .id(testBankSystem.getId())
                .name("Test Bank")
                .build();

        UserDTO userDTO = UserDTO.builder()
                .id(testUser.getId())
                .username("testuser")
                .bankSystem(bankSystemDTO)
                .rewardPoints(BigDecimal.valueOf(10000))
                .build();

        CategoryDTO categoryDTO = CategoryDTO.builder()
                .id(testCategory.getId())
                .name("Electronics")
                .build();

        ItemDTO itemDTO = ItemDTO.builder()
                .id(testItem.getId())
                .name("Wireless Headphones")
                .category(categoryDTO)
                .pointsRequired(BigDecimal.valueOf(5000))
                .build();

        RedemptionDTO dto = RedemptionDTO.builder()
                .id(1L)
                .user(userDTO)
                .item(itemDTO)
                .transactionId("TXN20240115143022789456")
                .pointsDeducted(BigDecimal.valueOf(5000))
                .redeemedAt(LocalDateTime.of(2024, 1, 15, 14, 30))
                .build();

        // Act
        RedemptionEntity entity = redemptionMapper.toEntity(dto);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getTransactionId()).isEqualTo("TXN20240115143022789456");
        assertThat(entity.getPointsDeducted()).isEqualByComparingTo(BigDecimal.valueOf(5000));
        
        // Verify nested user mapping
        assertThat(entity.getUser()).isNotNull();
        assertThat(entity.getUser().getUsername()).isEqualTo("testuser");
        
        // Verify nested item mapping
        assertThat(entity.getItem()).isNotNull();
        assertThat(entity.getItem().getName()).isEqualTo("Wireless Headphones");
        
        // Verify nested category within item
        assertThat(entity.getItem().getCategory()).isNotNull();
        assertThat(entity.getItem().getCategory().getName()).isEqualTo("Electronics");
    }

    /**
     * Test BankSystemMapper: Entity to DTO conversion.
     * Validates all bank system fields are mapped.
     */
    @Test
    void bankSystemMapper_toDTO_mapsEntityToDTOCorrectly() {
        // Act
        BankSystemDTO dto = bankSystemMapper.toDTO(testBankSystem);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(testBankSystem.getId());
        assertThat(dto.getName()).isEqualTo("Test Bank");
        assertThat(dto.getApiKey()).isEqualTo("test-api-key-12345");
        assertThat(dto.getActive()).isTrue();
    }

    /**
     * Test BankSystemMapper: DTO to Entity conversion.
     * Validates bidirectional mapping works correctly.
     */
    @Test
    void bankSystemMapper_toEntity_mapsDTOToEntityCorrectly() {
        // Arrange
        BankSystemDTO dto = BankSystemDTO.builder()
                .id(1L)
                .name("New Bank")
                .apiKey("new-api-key-67890")
                .active(true)
                .build();

        // Act
        BankSystemEntity entity = bankSystemMapper.toEntity(dto);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getName()).isEqualTo("New Bank");
        assertThat(entity.getApiKey()).isEqualTo("new-api-key-67890");
        assertThat(entity.getActive()).isTrue();
    }

    /**
     * Test CategoryMapper: List conversion from entities to DTOs.
     * Validates batch mapping works correctly.
     */
    @Test
    void categoryMapper_toDTOList_mapsListCorrectly() {
        // Arrange
        CategoryEntity category2 = new CategoryEntity();
        category2.setName("Home & Garden");
        category2.setDescription("Home improvement items");
        category2.setDisplayOrder(2);
        category2 = categoryRepository.save(category2);

        List<CategoryEntity> entities = List.of(testCategory, category2);

        // Act
        List<CategoryDTO> dtos = categoryMapper.toDTOList(entities);

        // Assert
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getName()).isEqualTo("Electronics");
        assertThat(dtos.get(1).getName()).isEqualTo("Home & Garden");
    }

    /**
     * Test ItemMapper: List conversion from entities to DTOs.
     * Validates batch mapping with nested objects works correctly.
     */
    @Test
    void itemMapper_toDTOList_mapsListWithNestedObjectsCorrectly() {
        // Arrange
        ItemEntity item2 = new ItemEntity();
        item2.setCategory(testCategory);
        item2.setName("Smart Watch");
        item2.setDescription("Fitness tracking watch");
        item2.setImageUrl("https://example.com/watch.jpg");
        item2.setPointsRequired(BigDecimal.valueOf(3000));
        item2.setAvailable(true);
        item2 = itemRepository.save(item2);

        List<ItemEntity> entities = List.of(testItem, item2);

        // Act
        List<ItemDTO> dtos = itemMapper.toDTOList(entities);

        // Assert
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getName()).isEqualTo("Wireless Headphones");
        assertThat(dtos.get(0).getCategory().getName()).isEqualTo("Electronics");
        assertThat(dtos.get(1).getName()).isEqualTo("Smart Watch");
        assertThat(dtos.get(1).getCategory().getName()).isEqualTo("Electronics");
    }

    /**
     * Test UserMapper: List conversion from entities to DTOs.
     * Validates batch mapping with nested bank system works correctly.
     */
    @Test
    void userMapper_toDTOList_mapsListWithNestedObjectsCorrectly() {
        // Arrange
        UserEntity user2 = new UserEntity();
        user2.setUsername("testuser2");
        user2.setPasswordHash("$2a$10$hashedpassword2");
        user2.setBankSystem(testBankSystem);
        user2.setRewardPoints(BigDecimal.valueOf(5000));
        user2.setAccountLocked(false);
        user2 = userRepository.save(user2);

        List<UserEntity> entities = List.of(testUser, user2);

        // Act
        List<UserDTO> dtos = userMapper.toDTOList(entities);

        // Assert
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getUsername()).isEqualTo("testuser");
        assertThat(dtos.get(0).getBankSystem().getName()).isEqualTo("Test Bank");
        assertThat(dtos.get(1).getUsername()).isEqualTo("testuser2");
        assertThat(dtos.get(1).getBankSystem().getName()).isEqualTo("Test Bank");
    }
}
