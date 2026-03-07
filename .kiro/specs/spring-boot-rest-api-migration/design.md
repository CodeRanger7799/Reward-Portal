# Design Document: Spring Boot REST API Migration

## Overview

This design document specifies the technical architecture for migrating the Struts-based Reward Redemption Portal to a modern Spring Boot REST API. The migration is iso-functional, preserving all existing functionality while modernizing the technology stack.

### Migration Scope

The design covers:
- REST API layer with Spring Web MVC controllers
- Service layer maintaining existing business logic
- Data access layer using Spring Data JPA repositories
- Security layer migrating from Apache Shiro to Spring Security with JWT
- Configuration management for multiple environments
- Comprehensive error handling and validation
- API documentation with OpenAPI/Swagger
- Testing strategy for unit and integration tests

### Technology Stack

- **Framework**: Spring Boot 3.2.x
- **Java Version**: Java 17 LTS
- **Build Tool**: Maven 3.9+ (Multi-module project)
- **Database**: PostgreSQL 12+ (existing schema preserved)
- **ORM**: Spring Data JPA with Hibernate 6.x
- **Security**: Spring Security 6.x with JWT
- **API Documentation**: OpenAPI 3.0 specification with code generation
- **Code Generation**: OpenAPI Generator Maven Plugin (for API models)
- **Object Mapping**: MapStruct 1.5+ (for DTO/Entity conversions)
- **Testing**: JUnit 5, MockMvc, Mockito, H2 (test database), jqwik (property-based testing)
- **Logging**: SLF4J with Logback
- **Connection Pooling**: HikariCP (Spring Boot default)

### Design Principles

1. **Iso-functional Migration**: All existing features preserved without modification
2. **RESTful Design**: Stateless API following REST principles
3. **Multi-Module Architecture**: Clear separation of concerns across Maven modules
4. **Contract-First API**: OpenAPI specification drives API model generation
5. **Explicit Object Mapping**: MapStruct for type-safe conversions (API↔DTO, DTO↔Entity)
6. **Security First**: JWT-based authentication with comprehensive authorization
7. **Backward Compatibility**: Maintain existing database schema and business rules
8. **Testability**: Comprehensive unit and integration test coverage
9. **Configuration Externalization**: Environment-specific configuration support


## Architecture

### High-Level Architecture

The application follows a multi-module Maven architecture with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────┐
│                     API Module                           │
│  (OpenAPI Spec + Generated API Models for Frontend)     │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   Facade Module                          │
│  (Controllers, Exception Advice, API↔DTO Mapping)       │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   Model Module                           │
│  (DTOs - Internal Data Transfer Objects)                │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                 Management Module                        │
│  (Services, Business Logic, DTO↔Entity Mapping)         │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                 DB Adapter Module                        │
│  (Repositories, JPA Entities, Database Access)           │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                PostgreSQL Database                       │
│  (Existing Schema - No Migration Required)               │
└─────────────────────────────────────────────────────────┘
```

### Multi-Module Maven Structure

```
reward-portal-parent/
├── pom.xml                          # Parent POM with dependency management
├── reward-portal-api/               # API Module
│   ├── pom.xml
│   └── src/main/resources/
│       └── openapi.yaml             # OpenAPI 3.0 specification
├── reward-portal-model/             # Model Module
│   ├── pom.xml
│   └── src/main/java/com/rewardportal/model/
│       ├── dto/
│       │   ├── UserDTO.java
│       │   ├── CategoryDTO.java
│       │   ├── ItemDTO.java
│       │   ├── RedemptionDTO.java
│       │   ├── LoginAttemptDTO.java
│       │   └── BankSystemDTO.java
│       └── enums/
│           └── AccountStatus.java
├── reward-portal-facade/            # Facade Module
│   ├── pom.xml
│   └── src/main/java/com/rewardportal/facade/
│       ├── controller/
│       │   ├── AuthController.java
│       │   ├── CatalogController.java
│       │   ├── RedemptionController.java
│       │   ├── UserController.java
│       │   └── BankController.java
│       ├── mapper/                  # MapStruct mappers (API ↔ DTO)
│       │   ├── AuthApiMapper.java
│       │   ├── CatalogApiMapper.java
│       │   ├── RedemptionApiMapper.java
│       │   ├── UserApiMapper.java
│       │   └── BankApiMapper.java
│       ├── exception/
│       │   ├── GlobalExceptionHandler.java
│       │   ├── InsufficientPointsException.java
│       │   ├── AccountLockedException.java
│       │   └── ResourceNotFoundException.java
│       └── config/
│           ├── SecurityConfig.java
│           ├── CorsConfig.java
│           └── OpenApiConfig.java
├── reward-portal-management/        # Management Module
│   ├── pom.xml
│   └── src/main/java/com/rewardportal/management/
│       ├── service/
│       │   ├── AuthenticationService.java
│       │   ├── CatalogService.java
│       │   ├── RedemptionService.java
│       │   ├── UserService.java
│       │   └── BankIntegrationService.java
│       ├── impl/
│       │   ├── AuthenticationServiceImpl.java
│       │   ├── CatalogServiceImpl.java
│       │   ├── RedemptionServiceImpl.java
│       │   ├── UserServiceImpl.java
│       │   └── BankIntegrationServiceImpl.java
│       ├── mapper/                  # MapStruct mappers (DTO ↔ Entity)
│       │   ├── UserMapper.java
│       │   ├── CategoryMapper.java
│       │   ├── ItemMapper.java
│       │   ├── RedemptionMapper.java
│       │   ├── LoginAttemptMapper.java
│       │   └── BankSystemMapper.java
│       ├── security/
│       │   ├── JwtTokenProvider.java
│       │   ├── JwtAuthenticationFilter.java
│       │   └── BankApiKeyAuthenticationFilter.java
│       └── util/
│           └── TransactionIdGenerator.java
└── reward-portal-db-adapter/        # DB Adapter Module
    ├── pom.xml
    └── src/main/java/com/rewardportal/db/
        ├── repository/
        │   ├── UserRepository.java
        │   ├── CategoryRepository.java
        │   ├── ItemRepository.java
        │   ├── RedemptionRepository.java
        │   ├── LoginAttemptRepository.java
        │   └── BankSystemRepository.java
        └── entity/
            ├── UserEntity.java
            ├── CategoryEntity.java
            ├── ItemEntity.java
            ├── RedemptionEntity.java
            ├── LoginAttemptEntity.java
            └── BankSystemEntity.java
```

### Module Dependencies

```
api (no dependencies)
  ↑
facade → model → management → db-adapter
  ↑        ↑         ↑            ↑
  └────────┴─────────┴────────────┘
         (MapStruct for conversions)
```

### Data Flow and Object Mapping

#### Request Flow (Frontend → Backend)

```
1. Frontend sends API Model (generated from OpenAPI)
   ↓
2. Facade Controller receives API Model
   ↓
3. MapStruct converts API Model → DTO (in Facade)
   ↓
4. Management Service receives DTO
   ↓
5. MapStruct converts DTO → Entity (in Management)
   ↓
6. DB Adapter Repository persists Entity
```

#### Response Flow (Backend → Frontend)

```
1. DB Adapter Repository returns Entity
   ↓
2. MapStruct converts Entity → DTO (in Management)
   ↓
3. Management Service returns DTO
   ↓
4. MapStruct converts DTO → API Model (in Facade)
   ↓
5. Facade Controller returns API Model
   ↓
6. Frontend receives API Model (matches OpenAPI spec)
```

### MapStruct Conversion Strategy

#### Facade Layer Mappers (API ↔ DTO)

```java
@Mapper(componentModel = "spring")
public interface AuthApiMapper {
    // API Model → DTO
    UserDTO toDTO(LoginRequest apiModel);
    
    // DTO → API Model
    LoginResponse toApiModel(UserDTO dto, String token, Long expiresIn);
}

@Mapper(componentModel = "spring")
public interface CatalogApiMapper {
    // DTO → API Model
    CategoryResponse toApiModel(CategoryDTO dto);
    List<CategoryResponse> toApiModelList(List<CategoryDTO> dtos);
    
    ItemResponse toApiModel(ItemDTO dto);
    List<ItemResponse> toApiModelList(List<ItemDTO> dtos);
}
```

#### Management Layer Mappers (DTO ↔ Entity)

```java
@Mapper(componentModel = "spring")
public interface UserMapper {
    // Entity → DTO
    UserDTO toDTO(UserEntity entity);
    List<UserDTO> toDTOList(List<UserEntity> entities);
    
    // DTO → Entity
    UserEntity toEntity(UserDTO dto);
    
    // Partial updates
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(UserDTO dto, @MappingTarget UserEntity entity);
}

@Mapper(componentModel = "spring")
public interface ItemMapper {
    // Entity → DTO (with nested category)
    @Mapping(source = "category", target = "category")
    ItemDTO toDTO(ItemEntity entity);
    
    // DTO → Entity
    @Mapping(source = "category", target = "category")
    ItemEntity toEntity(ItemDTO dto);
}
```


### Request Flow with Multi-Module Architecture

1. **Client Request** → HTTP request with API Model (generated from OpenAPI spec)
2. **CORS Filter** → Validates origin and headers
3. **JWT Authentication Filter** (Facade) → Validates JWT token, sets SecurityContext
4. **Controller** (Facade) → Receives API Model, validates request
5. **API→DTO Mapper** (Facade, MapStruct) → Converts API Model to DTO
6. **Service Layer** (Management) → Receives DTO, executes business logic
7. **DTO→Entity Mapper** (Management, MapStruct) → Converts DTO to Entity
8. **Repository Layer** (DB Adapter) → Performs database operations via JPA
9. **Entity→DTO Mapper** (Management, MapStruct) → Converts Entity back to DTO
10. **DTO→API Mapper** (Facade, MapStruct) → Converts DTO to API Model
11. **Response** → JSON response with API Model matching OpenAPI spec

### Security Architecture

#### JWT Authentication Flow

```
1. User submits credentials → POST /api/auth/login
2. AuthenticationService validates credentials
3. If valid, JwtTokenProvider generates JWT token
4. Token returned to client with user information
5. Client includes token in Authorization header for subsequent requests
6. JwtAuthenticationFilter validates token on each request
7. If valid, user context set in SecurityContext
8. Controller methods execute with authenticated user
```

#### Bank API Key Authentication Flow

```
1. Bank system submits request with API key → POST /api/bank/points
2. BankApiKeyAuthenticationFilter extracts API key from Authorization header
3. BankSystemRepository validates API key and active status
4. If valid, bank context set in SecurityContext
5. Controller method executes with authenticated bank system
```

### Transaction Management

- All service methods that modify data are annotated with `@Transactional`
- Redemption operations use transaction isolation to prevent race conditions
- Database rollback occurs automatically on any exception
- Optimistic locking prevents concurrent modification issues


## Components and Interfaces

### REST API Endpoints

#### Authentication Endpoints

**POST /api/auth/login**
- **Description**: Authenticate user and return JWT token
- **Request Body**:
  ```json
  {
    "username": "string",
    "password": "string"
  }
  ```
- **Success Response** (200 OK):
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "john.doe",
    "expiresIn": 1800
  }
  ```
- **Error Responses**:
  - 401 Unauthorized: Invalid credentials
  - 403 Forbidden: Account locked
  - 400 Bad Request: Validation errors

**POST /api/auth/logout**
- **Description**: Invalidate JWT token (client-side token removal)
- **Headers**: `Authorization: Bearer <token>`
- **Success Response** (200 OK):
  ```json
  {
    "message": "Logout successful"
  }
  ```

#### Catalog Endpoints

**GET /api/categories**
- **Description**: Retrieve all categories ordered by display_order
- **Headers**: `Authorization: Bearer <token>`
- **Success Response** (200 OK):
  ```json
  [
    {
      "id": 1,
      "name": "Electronics",
      "description": "Electronic devices and gadgets",
      "displayOrder": 1
    }
  ]
  ```

**GET /api/categories/{categoryId}/items**
- **Description**: Retrieve available items for a category
- **Headers**: `Authorization: Bearer <token>`
- **Path Parameters**: `categoryId` (Long)
- **Success Response** (200 OK):
  ```json
  [
    {
      "id": 1,
      "name": "Wireless Headphones",
      "description": "Premium noise-cancelling headphones",
      "imageUrl": "https://example.com/images/headphones.jpg",
      "pointsRequired": 5000.00,
      "category": {
        "id": 1,
        "name": "Electronics"
      }
    }
  ]
  ```
- **Error Responses**:
  - 404 Not Found: Category does not exist

**GET /api/items/{itemId}**
- **Description**: Retrieve detailed information for a specific item
- **Headers**: `Authorization: Bearer <token>`
- **Path Parameters**: `itemId` (Long)
- **Success Response** (200 OK):
  ```json
  {
    "id": 1,
    "name": "Wireless Headphones",
    "description": "Premium noise-cancelling headphones with 30-hour battery life",
    "imageUrl": "https://example.com/images/headphones.jpg",
    "pointsRequired": 5000.00,
    "available": true,
    "category": {
      "id": 1,
      "name": "Electronics",
      "description": "Electronic devices and gadgets"
    }
  }
  ```
- **Error Responses**:
  - 404 Not Found: Item does not exist


#### Redemption Endpoints

**POST /api/redemptions**
- **Description**: Redeem an item using reward points
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
  ```json
  {
    "itemId": 1
  }
  ```
- **Success Response** (201 Created):
  ```json
  {
    "id": 123,
    "transactionId": "TXN20240115143022789456",
    "itemId": 1,
    "itemName": "Wireless Headphones",
    "pointsDeducted": 5000.00,
    "redeemedAt": "2024-01-15T14:30:22.789Z",
    "remainingPoints": 3500.00
  }
  ```
- **Error Responses**:
  - 400 Bad Request: Insufficient points
  - 404 Not Found: Item does not exist or not available
  - 500 Internal Server Error: Transaction failed

#### User Dashboard Endpoints

**GET /api/users/me**
- **Description**: Retrieve current user information
- **Headers**: `Authorization: Bearer <token>`
- **Success Response** (200 OK):
  ```json
  {
    "id": 1,
    "username": "john.doe",
    "rewardPoints": 8500.00,
    "accountLocked": false,
    "lastLoginAt": "2024-01-15T14:30:22.789Z",
    "bankName": "First National Bank"
  }
  ```

**GET /api/users/me/redemptions**
- **Description**: Retrieve redemption history with pagination
- **Headers**: `Authorization: Bearer <token>`
- **Query Parameters**:
  - `page` (int, default: 0)
  - `size` (int, default: 10)
- **Success Response** (200 OK):
  ```json
  {
    "content": [
      {
        "id": 123,
        "transactionId": "TXN20240115143022789456",
        "itemName": "Wireless Headphones",
        "pointsDeducted": 5000.00,
        "redeemedAt": "2024-01-15T14:30:22.789Z"
      }
    ],
    "page": 0,
    "size": 10,
    "totalElements": 25,
    "totalPages": 3
  }
  ```

#### Bank Integration Endpoints

**POST /api/bank/points**
- **Description**: Update user reward points (bank system only)
- **Headers**: `Authorization: ApiKey <api-key>`
- **Request Body**:
  ```json
  {
    "userId": 1,
    "points": 1000.00,
    "bankSystemId": 1
  }
  ```
- **Success Response** (200 OK):
  ```json
  {
    "userId": 1,
    "previousBalance": 8500.00,
    "pointsAdded": 1000.00,
    "newBalance": 9500.00,
    "timestamp": "2024-01-15T14:30:22.789Z"
  }
  ```
- **Error Responses**:
  - 401 Unauthorized: Invalid API key
  - 400 Bad Request: Negative points value
  - 404 Not Found: User or bank system not found


### Service Layer Interfaces

#### AuthenticationService

```java
public interface AuthenticationService {
    /**
     * Authenticate user with username and password
     * @throws AccountLockedException if account is locked
     * @throws BadCredentialsException if credentials are invalid
     */
    LoginResponse authenticate(String username, String password);
    
    /**
     * Record login attempt and check for account lockout
     */
    void recordLoginAttempt(String username, boolean success, String ipAddress);
    
    /**
     * Check if account should be locked based on failed attempts
     */
    boolean shouldLockAccount(String username);
    
    /**
     * Lock user account for 30 minutes
     */
    void lockAccount(Long userId);
    
    /**
     * Check if account lock has expired
     */
    boolean isAccountLocked(User user);
}
```

#### CatalogService

```java
public interface CatalogService {
    /**
     * Retrieve all categories ordered by display_order
     */
    List<CategoryResponse> getAllCategories();
    
    /**
     * Retrieve available items for a category
     * @throws ResourceNotFoundException if category not found
     */
    List<ItemResponse> getItemsByCategory(Long categoryId);
    
    /**
     * Retrieve item details
     * @throws ResourceNotFoundException if item not found
     */
    ItemResponse getItemById(Long itemId);
}
```

#### RedemptionService

```java
public interface RedemptionService {
    /**
     * Redeem an item for a user
     * @throws InsufficientPointsException if user lacks points
     * @throws ResourceNotFoundException if item not found or unavailable
     */
    @Transactional
    RedemptionResponse redeemItem(Long userId, Long itemId);
    
    /**
     * Generate unique transaction ID
     */
    String generateTransactionId();
    
    /**
     * Retrieve redemption history with pagination
     */
    Page<RedemptionResponse> getRedemptionHistory(Long userId, Pageable pageable);
}
```

#### UserService

```java
public interface UserService {
    /**
     * Retrieve user information
     * @throws ResourceNotFoundException if user not found
     */
    UserInfoResponse getUserInfo(Long userId);
    
    /**
     * Update user's last login timestamp
     */
    void updateLastLogin(Long userId);
}
```

#### BankIntegrationService

```java
public interface BankIntegrationService {
    /**
     * Update user points from bank system
     * @throws ResourceNotFoundException if user or bank system not found
     * @throws IllegalArgumentException if points are negative
     */
    @Transactional
    PointsUpdateResponse updateUserPoints(Long userId, BigDecimal points, Long bankSystemId);
    
    /**
     * Validate bank system API key
     */
    BankSystem validateApiKey(String apiKey);
}
```


### Security Components

#### JwtTokenProvider

```java
public class JwtTokenProvider {
    /**
     * Generate JWT token with user information
     * @param userId User ID to include in token
     * @param username Username to include in token
     * @return JWT token string
     */
    String generateToken(Long userId, String username);
    
    /**
     * Validate JWT token signature and expiration
     * @return true if token is valid
     */
    boolean validateToken(String token);
    
    /**
     * Extract user ID from JWT token
     */
    Long getUserIdFromToken(String token);
    
    /**
     * Extract username from JWT token
     */
    String getUsernameFromToken(String token);
    
    /**
     * Get token expiration time in seconds
     */
    long getExpirationTime();
}
```

#### JwtAuthenticationFilter

```java
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    /**
     * Filter that extracts JWT token from Authorization header,
     * validates it, and sets authentication in SecurityContext
     */
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException;
}
```

#### BankApiKeyAuthenticationFilter

```java
public class BankApiKeyAuthenticationFilter extends OncePerRequestFilter {
    /**
     * Filter that extracts API key from Authorization header,
     * validates it against bank_systems table, and sets
     * authentication in SecurityContext for bank endpoints
     */
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException;
}
```


## Data Models

### Three-Layer Object Model

The application uses three distinct object types with explicit conversions:

1. **API Models** (reward-portal-api): Generated from OpenAPI spec, used for frontend communication
2. **DTOs** (reward-portal-model): Internal data transfer objects, used between facade and management layers
3. **Entities** (reward-portal-db-adapter): JPA entities mapped to database tables

### JPA Entity Mappings (DB Adapter Module)

All entities map to the existing PostgreSQL database schema without modifications. Entity classes are suffixed with "Entity" to distinguish them from DTOs.

#### UserEntity

```java
@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String username;
    
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_id", nullable = false)
    private BankSystemEntity bankSystem;
    
    @Column(name = "reward_points", nullable = false, precision = 10, scale = 2)
    private BigDecimal rewardPoints = BigDecimal.ZERO;
    
    @Column(name = "account_locked", nullable = false)
    private Boolean accountLocked = false;
    
    @Column(name = "lock_until")
    private LocalDateTime lockUntil;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

#### CategoryEntity

```java
@Entity
@Table(name = "categories")
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<ItemEntity> items = new ArrayList<>();
}
```

#### ItemEntity

```java
@Entity
@Table(name = "items")
public class ItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(length = 2000)
    private String description;
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @Column(name = "points_required", nullable = false, precision = 10, scale = 2)
    private BigDecimal pointsRequired;
    
    @Column(nullable = false)
    private Boolean available = true;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```


#### RedemptionEntity

```java
@Entity
@Table(name = "redemptions")
public class RedemptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;
    
    @Column(name = "transaction_id", nullable = false, unique = true, length = 30)
    private String transactionId;
    
    @Column(name = "points_deducted", nullable = false, precision = 10, scale = 2)
    private BigDecimal pointsDeducted;
    
    @Column(name = "redeemed_at", nullable = false, updatable = false)
    private LocalDateTime redeemedAt;
    
    @PrePersist
    protected void onCreate() {
        redeemedAt = LocalDateTime.now();
    }
}
```

#### LoginAttemptEntity

```java
@Entity
@Table(name = "login_attempts")
public class LoginAttemptEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String username;
    
    @Column(nullable = false)
    private Boolean success;
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;
    
    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}
```

#### BankSystemEntity

```java
@Entity
@Table(name = "bank_systems")
public class BankSystemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    
    @Column(name = "api_key", nullable = false, unique = true, length = 255)
    private String apiKey;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @Column(name = "ip_whitelist")
    private String ipWhitelist;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```


### Spring Data JPA Repositories (DB Adapter Module)

#### UserRepository

```java
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    
    @Query("SELECT u FROM UserEntity u JOIN FETCH u.bankSystem WHERE u.username = :username")
    Optional<UserEntity> findByUsernameWithBank(@Param("username") String username);
}
```

#### CategoryRepository

```java
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    List<CategoryEntity> findAllByOrderByDisplayOrderAsc();
}
```

#### ItemRepository

```java
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {
    @Query("SELECT i FROM ItemEntity i JOIN FETCH i.category WHERE i.category.id = :categoryId AND i.available = true")
    List<ItemEntity> findAvailableItemsByCategory(@Param("categoryId") Long categoryId);
    
    @Query("SELECT i FROM ItemEntity i JOIN FETCH i.category WHERE i.id = :itemId")
    Optional<ItemEntity> findByIdWithCategory(@Param("itemId") Long itemId);
}
```

#### RedemptionRepository

```java
public interface RedemptionRepository extends JpaRepository<RedemptionEntity, Long> {
    Page<RedemptionEntity> findByUserIdOrderByRedeemedAtDesc(Long userId, Pageable pageable);
    
    boolean existsByTransactionId(String transactionId);
}
```

#### LoginAttemptRepository

```java
public interface LoginAttemptRepository extends JpaRepository<LoginAttemptEntity, Long> {
    @Query("SELECT la FROM LoginAttemptEntity la WHERE la.username = :username " +
           "AND la.success = false AND la.timestamp > :since")
    List<LoginAttemptEntity> findFailedAttemptsSince(
        @Param("username") String username,
        @Param("since") LocalDateTime since
    );
}
```

#### BankSystemRepository

```java
public interface BankSystemRepository extends JpaRepository<BankSystemEntity, Long> {
    Optional<BankSystemEntity> findByApiKey(String apiKey);
    
    @Query("SELECT bs FROM BankSystemEntity bs WHERE bs.apiKey = :apiKey AND bs.active = true")
    Optional<BankSystemEntity> findActiveByApiKey(@Param("apiKey") String apiKey);
}
```

### Data Transfer Objects - DTOs (Model Module)

DTOs are used for internal communication between facade and management layers. They are independent of both API models and database entities.

#### UserDTO

```java
public class UserDTO {
    private Long id;
    private String username;
    private String passwordHash;
    private BankSystemDTO bankSystem;
    private BigDecimal rewardPoints;
    private Boolean accountLocked;
    private LocalDateTime lockUntil;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}
```

#### CategoryDTO

```java
public class CategoryDTO {
    private Long id;
    private String name;
    private String description;
    private Integer displayOrder;
}
```

#### ItemDTO

```java
public class ItemDTO {
    private Long id;
    private CategoryDTO category;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal pointsRequired;
    private Boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### RedemptionDTO

```java
public class RedemptionDTO {
    private Long id;
    private UserDTO user;
    private ItemDTO item;
    private String transactionId;
    private BigDecimal pointsDeducted;
    private LocalDateTime redeemedAt;
}
```

#### LoginAttemptDTO

```java
public class LoginAttemptDTO {
    private Long id;
    private String username;
    private Boolean success;
    private String ipAddress;
    private LocalDateTime timestamp;
}
```

#### BankSystemDTO

```java
public class BankSystemDTO {
    private Long id;
    private String name;
    private String apiKey;
    private Boolean active;
    private String ipWhitelist;
    private LocalDateTime createdAt;
}
```

### API Models (API Module - Generated from OpenAPI)

API models are generated from the OpenAPI specification using the OpenAPI Generator Maven Plugin. These models define the contract between frontend and backend.

Example OpenAPI schema definitions:

```yaml
components:
  schemas:
    LoginRequest:
      type: object
      required:
        - username
        - password
      properties:
        username:
          type: string
          minLength: 1
        password:
          type: string
          minLength: 1
    
    LoginResponse:
      type: object
      properties:
        token:
          type: string
        userId:
          type: integer
          format: int64
        username:
          type: string
        expiresIn:
          type: integer
          format: int64
    
    CategoryResponse:
      type: object
      properties:
        id:
          type: integer
          format: int64
        name:
          type: string
        description:
          type: string
        displayOrder:
          type: integer
    
    ItemResponse:
      type: object
      properties:
        id:
          type: integer
          format: int64
        name:
          type: string
        description:
          type: string
        imageUrl:
          type: string
        pointsRequired:
          type: number
          format: double
        available:
          type: boolean
        category:
          $ref: '#/components/schemas/CategorySummary'
    
    CategorySummary:
      type: object
      properties:
        id:
          type: integer
          format: int64
        name:
          type: string
```

The OpenAPI Generator will create Java classes like `LoginRequest`, `LoginResponse`, `CategoryResponse`, `ItemResponse`, etc. in the `reward-portal-api` module.


## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property Reflection

After analyzing all acceptance criteria, I identified the following redundancies and consolidations:

- Properties 3.6, 5.9, 6.10, 7.9 all test authentication requirements for different endpoint groups → Consolidated into Property 1
- Properties 7.2, 7.3, 7.4 all test user info response fields → Consolidated into Property 2
- Properties 5.7 and 5.8 both test 404 responses for invalid IDs → Consolidated into Property 3
- Properties 9.3, 9.4, 9.5, 9.6 all test HTTP status codes for different error types → Consolidated into Property 4
- Properties 6.4, 6.5, 6.6 all test successful redemption behavior → Consolidated into Property 5
- Properties 4.2, 4.3, 4.4, 4.5 all test account lockout behavior → Consolidated into Property 6
- Properties 11.3, 11.4, 11.5, 11.6 all test CORS configuration → Consolidated into Property 7

### Authentication and Authorization Properties

### Property 1: Protected endpoints require valid JWT authentication

*For any* protected API endpoint (catalog, redemption, user dashboard), when a request is made without a valid JWT token, the API should return HTTP 401 Unauthorized.

**Validates: Requirements 3.6, 5.9, 6.10, 7.9**

### Property 2: Valid credentials produce valid JWT tokens

*For any* user with valid credentials, when authentication is successful, the returned JWT token should contain the user ID and username in its payload and have a 30-minute expiration.

**Validates: Requirements 3.3, 3.10, 3.8**

### Property 3: Invalid credentials are rejected

*For any* authentication attempt with invalid credentials, the API should return HTTP 401 Unauthorized.

**Validates: Requirements 3.4**

### Account Lockout Properties

### Property 4: Login attempts are recorded

*For any* login attempt (successful or failed), the API should create a record in the login_attempts table with username, success status, IP address, and timestamp.

**Validates: Requirements 4.1**

### Property 5: Account lockout after failed attempts

*For any* user account, when 5 consecutive failed login attempts occur within 15 minutes, the account should be locked with lock_until set to 30 minutes from the lock time, and subsequent login attempts should return HTTP 403 Forbidden until the lock expires.

**Validates: Requirements 4.2, 4.3, 4.4, 4.5, 4.7**

### Property 6: Successful login resets failed attempts

*For any* user account with previous failed login attempts, when a successful login occurs, the failed attempt counter should be reset to zero.

**Validates: Requirements 4.6**


### Catalog Browsing Properties

### Property 7: Categories are ordered by display order

*For any* request to GET /api/categories, the returned categories should be sorted in ascending order by their display_order field.

**Validates: Requirements 5.4**

### Property 8: Only available items are returned

*For any* request to GET /api/categories/{categoryId}/items, all returned items should have available = true.

**Validates: Requirements 5.5**

### Property 9: Item responses contain required fields

*For any* item response, the JSON should include id, name, description, imageUrl, pointsRequired, and category information (id and name).

**Validates: Requirements 5.6**

### Property 10: Invalid resource IDs return 404

*For any* request to an endpoint with an invalid categoryId or itemId, the API should return HTTP 404 Not Found.

**Validates: Requirements 5.7, 5.8**

### Redemption Properties

### Property 11: Sufficient points check

*For any* redemption request, the API should verify that the user's current reward points are greater than or equal to the item's points_required before processing.

**Validates: Requirements 6.2**

### Property 12: Insufficient points rejection

*For any* redemption request where the user has insufficient points, the API should return HTTP 400 Bad Request with an error message and not modify the user's balance.

**Validates: Requirements 6.3**

### Property 13: Successful redemption updates state

*For any* successful redemption, the API should: (1) deduct the item's points_required from the user's reward_points, (2) create a redemption record with a unique transaction ID, (3) return HTTP 201 Created with redemption details including remaining points.

**Validates: Requirements 6.4, 6.5, 6.6**

### Property 14: Transaction ID format

*For any* generated transaction ID, it should start with "TXN" followed by a timestamp and random digits, matching the format "TXN" + YYYYMMDDHHmmssSSS + random digits.

**Validates: Requirements 6.7**

### Property 15: Redemption atomicity

*For any* redemption operation, if any part of the transaction fails (points deduction, redemption record creation), all changes should be rolled back and the API should return HTTP 500 Internal Server Error.

**Validates: Requirements 6.8, 6.9**

### User Dashboard Properties

### Property 16: User info response completeness

*For any* request to GET /api/users/me, the response should include userId, username, rewardPoints (current balance), accountLocked status, lastLoginAt timestamp, and bankName.

**Validates: Requirements 7.2, 7.3, 7.4**

### Property 17: Redemption history pagination

*For any* request to GET /api/users/me/redemptions with page and size parameters, the API should return a paginated response with the specified page and size, and redemptions sorted in descending order by redeemedAt.

**Validates: Requirements 7.6, 7.8**


### Bank Integration Properties

### Property 18: Bank API key authentication

*For any* request to POST /api/bank/points, the API should validate the API key from the Authorization header against the bank_systems table and only process requests with valid, active API keys.

**Validates: Requirements 8.2, 8.7**

### Property 19: Valid bank requests update points

*For any* bank points update request with a valid API key, existing user, and positive points value, the API should add the points to the user's reward_points balance.

**Validates: Requirements 8.3**

### Property 20: Invalid bank API key rejection

*For any* bank points update request with an invalid API key, the API should return HTTP 401 Unauthorized without modifying any data.

**Validates: Requirements 8.4**

### Property 21: Negative points rejection

*For any* bank points update request with a negative points value, the API should return HTTP 400 Bad Request without modifying any data.

**Validates: Requirements 8.5**

### Property 22: Non-existent user rejection

*For any* bank points update request for a non-existent user, the API should return HTTP 404 Not Found.

**Validates: Requirements 8.6**

### Error Handling Properties

### Property 23: Error response format

*For any* error response, the JSON should include timestamp, status (HTTP code), error (error type), message (description), and path (request URI).

**Validates: Requirements 9.1**

### Property 24: Validation error details

*For any* request that fails validation, the API should return HTTP 400 Bad Request with field-level error details indicating which fields failed validation and why.

**Validates: Requirements 9.2**

### Property 25: HTTP status code consistency

*For any* error scenario, the API should return the appropriate HTTP status code: 404 for resource not found, 401 for authentication failure, 403 for authorization failure, 500 for internal errors.

**Validates: Requirements 9.3, 9.4, 9.5, 9.6**

### Property 26: No sensitive information in errors

*For any* error response, the message should not expose sensitive information such as database details, internal paths, or security configuration.

**Validates: Requirements 9.8**

### CORS Properties

### Property 27: CORS headers for allowed origins

*For any* request from a configured allowed origin, the API should include appropriate CORS headers (Access-Control-Allow-Origin, Access-Control-Allow-Methods, Access-Control-Allow-Headers, Access-Control-Expose-Headers) in the response.

**Validates: Requirements 11.1, 11.3, 11.4, 11.5**

### Property 28: CORS preflight support

*For any* OPTIONS preflight request to an API endpoint, the API should return HTTP 200 OK with appropriate CORS headers indicating allowed methods and headers.

**Validates: Requirements 11.6**


## Error Handling

### Global Exception Handler

A `@RestControllerAdvice` class handles all exceptions and converts them to consistent JSON error responses.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
        ResourceNotFoundException ex, 
        HttpServletRequest request
    ) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error("Not Found")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(InsufficientPointsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientPoints(
        InsufficientPointsException ex,
        HttpServletRequest request
    ) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Bad Request")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ErrorResponse> handleAccountLocked(
        AccountLockedException ex,
        HttpServletRequest request
    ) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.FORBIDDEN.value())
            .error("Forbidden")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
        MethodArgumentNotValidException ex,
        HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            fieldErrors.put(error.getField(), error.getDefaultMessage())
        );
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Validation Failed")
            .message("Request validation failed")
            .path(request.getRequestURI())
            .fieldErrors(fieldErrors)
            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
        BadCredentialsException ex,
        HttpServletRequest request
    ) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.UNAUTHORIZED.value())
            .error("Unauthorized")
            .message("Invalid username or password")
            .path(request.getRequestURI())
            .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
        Exception ex,
        HttpServletRequest request
    ) {
        // Log full stack trace for debugging
        log.error("Unexpected error occurred", ex);
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("Internal Server Error")
            .message("An unexpected error occurred")
            .path(request.getRequestURI())
            .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

### Custom Exceptions

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

public class InsufficientPointsException extends RuntimeException {
    public InsufficientPointsException(String message) {
        super(message);
    }
}

public class AccountLockedException extends RuntimeException {
    public AccountLockedException(String message) {
        super(message);
    }
}
```

### Error Handling Strategy

1. **Domain Exceptions**: Business logic violations throw custom exceptions (InsufficientPointsException, AccountLockedException)
2. **Resource Not Found**: Missing entities throw ResourceNotFoundException
3. **Validation Errors**: Bean validation failures are caught and formatted with field details
4. **Authentication Errors**: Spring Security exceptions are caught and formatted consistently
5. **Database Errors**: JPA/Hibernate exceptions are caught and logged with sanitized messages
6. **Generic Errors**: Unexpected exceptions are caught, logged with full stack trace, and return generic message to client


## Testing Strategy

### Dual Testing Approach

The testing strategy employs both unit tests and property-based tests to ensure comprehensive coverage:

- **Unit Tests**: Verify specific examples, edge cases, and error conditions
- **Property-Based Tests**: Verify universal properties across all inputs

Both approaches are complementary and necessary. Unit tests catch concrete bugs in specific scenarios, while property-based tests verify general correctness across a wide range of inputs.

### Property-Based Testing

#### Framework Selection

We will use **jqwik** (https://jqwik.net/) as the property-based testing library for Java. Jqwik integrates seamlessly with JUnit 5 and provides powerful generators for creating random test data.

#### Configuration

Each property-based test will:
- Run a minimum of 100 iterations to ensure comprehensive input coverage
- Include a comment tag referencing the design document property
- Use jqwik's `@Property` annotation instead of JUnit's `@Test`

#### Example Property Test

```java
@Property(tries = 100)
@Label("Feature: spring-boot-rest-api-migration, Property 2: Valid credentials produce valid JWT tokens")
void validCredentialsProduceValidJwtTokens(
    @ForAll @AlphaChars @StringLength(min = 5, max = 20) String username,
    @ForAll @AlphaChars @StringLength(min = 8, max = 30) String password
) {
    // Arrange: Create user with generated credentials
    User user = createTestUser(username, password);
    
    // Act: Authenticate
    LoginResponse response = authenticationService.authenticate(username, password);
    
    // Assert: Token contains user info and has correct expiration
    assertThat(response.getToken()).isNotNull();
    assertThat(jwtTokenProvider.getUserIdFromToken(response.getToken()))
        .isEqualTo(user.getId());
    assertThat(jwtTokenProvider.getUsernameFromToken(response.getToken()))
        .isEqualTo(username);
    assertThat(response.getExpiresIn()).isEqualTo(1800); // 30 minutes
}
```

### Unit Testing Strategy

#### Service Layer Tests

Service layer tests use Mockito to mock repository dependencies and focus on business logic:

```java
@ExtendWith(MockitoExtension.class)
class RedemptionServiceTest {
    
    @Mock
    private RedemptionRepository redemptionRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private ItemRepository itemRepository;
    
    @InjectMocks
    private RedemptionServiceImpl redemptionService;
    
    @Test
    void redeemItem_withSufficientPoints_success() {
        // Arrange
        User user = createUserWithPoints(10000.00);
        Item item = createItem(5000.00);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(item));
        
        // Act
        RedemptionResponse response = redemptionService.redeemItem(1L, 1L);
        
        // Assert
        assertThat(response.getPointsDeducted()).isEqualByComparingTo("5000.00");
        assertThat(response.getRemainingPoints()).isEqualByComparingTo("5000.00");
        verify(redemptionRepository).save(any(Redemption.class));
    }
    
    @Test
    void redeemItem_withInsufficientPoints_throwsException() {
        // Arrange
        User user = createUserWithPoints(3000.00);
        Item item = createItem(5000.00);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(item));
        
        // Act & Assert
        assertThatThrownBy(() -> redemptionService.redeemItem(1L, 1L))
            .isInstanceOf(InsufficientPointsException.class)
            .hasMessageContaining("Insufficient points");
    }
}
```


#### Controller Integration Tests

Controller tests use MockMvc and an in-memory H2 database to test the full request/response cycle:

```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RedemptionControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Test
    void redeemItem_withValidRequest_returnsCreated() throws Exception {
        // Arrange
        User user = createAndSaveUser(10000.00);
        Item item = createAndSaveItem(5000.00);
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        
        RedemptionRequest request = new RedemptionRequest();
        request.setItemId(item.getId());
        
        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.transactionId").exists())
            .andExpect(jsonPath("$.pointsDeducted").value(5000.00))
            .andExpect(jsonPath("$.remainingPoints").value(5000.00));
    }
    
    @Test
    void redeemItem_withoutAuthentication_returnsUnauthorized() throws Exception {
        // Arrange
        RedemptionRequest request = new RedemptionRequest();
        request.setItemId(1L);
        
        // Act & Assert
        mockMvc.perform(post("/api/redemptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnauthorized());
    }
}
```

#### Security Tests

Security configuration tests verify authentication and authorization:

```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigurationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void protectedEndpoint_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/categories"))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    void protectedEndpoint_withExpiredToken_returnsUnauthorized() throws Exception {
        String expiredToken = createExpiredToken();
        
        mockMvc.perform(get("/api/categories")
                .header("Authorization", "Bearer " + expiredToken))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    void bankEndpoint_withValidApiKey_returnsOk() throws Exception {
        BankSystem bank = createAndSaveBankSystem();
        
        mockMvc.perform(post("/api/bank/points")
                .header("Authorization", "ApiKey " + bank.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":1,\"points\":1000,\"bankSystemId\":1}"))
            .andExpect(status().isOk());
    }
}
```

### Test Database Configuration

Integration tests use H2 in-memory database with the following configuration:

```yaml
# application-test.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  jpa:
    hibernate:
      ddl-auto: create-drop
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect
  h2:
    console:
      enabled: true
```

### Coverage Goals

- Minimum 80% code coverage for service and controller layers
- 100% coverage of critical paths (authentication, redemption, account lockout)
- All error handling paths tested
- All security configurations tested

### Test Organization

```
src/test/java/com/rewardportal
├── controller/
│   ├── AuthControllerTest.java
│   ├── CatalogControllerTest.java
│   ├── RedemptionControllerTest.java
│   ├── UserControllerTest.java
│   └── BankControllerTest.java
├── service/
│   ├── AuthenticationServiceTest.java
│   ├── CatalogServiceTest.java
│   ├── RedemptionServiceTest.java
│   ├── UserServiceTest.java
│   └── BankIntegrationServiceTest.java
├── security/
│   ├── JwtTokenProviderTest.java
│   ├── JwtAuthenticationFilterTest.java
│   └── SecurityConfigurationTest.java
└── property/
    ├── AuthenticationPropertiesTest.java
    ├── RedemptionPropertiesTest.java
    ├── CatalogPropertiesTest.java
    └── ErrorHandlingPropertiesTest.java
```

### Property Test Tags

Each property-based test must include a comment tag in the format:

```
Feature: spring-boot-rest-api-migration, Property {number}: {property_text}
```

This ensures traceability between design properties and test implementation.


## Configuration

### Application Configuration

#### application.yml (Development)

```yaml
spring:
  application:
    name: reward-portal-api
  
  datasource:
    url: jdbc:postgresql://localhost:5432/reward_portal
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:postgres}
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
  
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
    show-sql: false
  
  security:
    jwt:
      secret: ${JWT_SECRET:changeme-this-is-not-secure-for-production}
      expiration: 1800 # 30 minutes in seconds
  
server:
  port: 8080
  error:
    include-message: always
    include-binding-errors: always

cors:
  allowed-origins:
    - http://localhost:3000
    - http://localhost:5173
  allowed-methods:
    - GET
    - POST
    - PUT
    - DELETE
    - OPTIONS
  allowed-headers:
    - Content-Type
    - Authorization
  exposed-headers:
    - Authorization

logging:
  level:
    root: INFO
    com.rewardportal: DEBUG
    org.springframework.security: DEBUG
    org.hibernate.SQL: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
  endpoint:
    health:
      show-details: always
```

#### application-prod.yml (Production)

```yaml
spring:
  datasource:
    url: ${DATABASE_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
  
  jpa:
    show-sql: false
    properties:
      hibernate:
        format_sql: false
  
  security:
    jwt:
      secret: ${JWT_SECRET}
      expiration: 1800

server:
  port: ${PORT:8080}
  error:
    include-message: never
    include-binding-errors: never
    include-stacktrace: never

cors:
  allowed-origins:
    - ${FRONTEND_URL}

logging:
  level:
    root: WARN
    com.rewardportal: INFO
  file:
    name: /var/log/reward-portal/application.log
    max-size: 10MB
    max-history: 30
```

### Security Configuration

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    private BankApiKeyAuthenticationFilter bankApiKeyAuthenticationFilter;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/bank/**").hasRole("BANK_SYSTEM")
                .requestMatchers("/api/**").authenticated()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/actuator/health", "/actuator/metrics").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, 
                UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(bankApiKeyAuthenticationFilter,
                JwtAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        configuration.setAllowedMethods(corsProperties.getAllowedMethods());
        configuration.setAllowedHeaders(corsProperties.getAllowedHeaders());
        configuration.setExposedHeaders(corsProperties.getExposedHeaders());
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

### JWT Configuration

```java
@Configuration
@ConfigurationProperties(prefix = "spring.security.jwt")
public class JwtConfig {
    private String secret;
    private Long expiration;
    
    // Getters and setters
}
```

### OpenAPI Configuration

```java
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Reward Portal API")
                .version("1.0")
                .description("REST API for Reward Redemption Portal")
                .contact(new Contact()
                    .name("API Support")
                    .email("support@rewardportal.com")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new Components()
                .addSecuritySchemes("Bearer Authentication", 
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Enter JWT token")));
    }
}
```

### Maven Dependencies

#### Parent POM (reward-portal-parent/pom.xml)

```xml
<project>
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.rewardportal</groupId>
    <artifactId>reward-portal-parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    
    <modules>
        <module>reward-portal-api</module>
        <module>reward-portal-model</module>
        <module>reward-portal-db-adapter</module>
        <module>reward-portal-management</module>
        <module>reward-portal-facade</module>
    </modules>
    
    <properties>
        <java.version>17</java.version>
        <spring-boot.version>3.2.0</spring-boot.version>
        <mapstruct.version>1.5.5.Final</mapstruct.version>
        <lombok.version>1.18.30</lombok.version>
        <openapi-generator.version>7.2.0</openapi-generator.version>
        <jjwt.version>0.12.3</jjwt.version>
        <jqwik.version>1.8.2</jqwik.version>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct</artifactId>
                <version>${mapstruct.version}</version>
            </dependency>
            <dependency>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>${lombok.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.11.0</version>
                    <configuration>
                        <source>17</source>
                        <target>17</target>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.mapstruct</groupId>
                                <artifactId>mapstruct-processor</artifactId>
                                <version>${mapstruct.version}</version>
                            </path>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>${lombok.version}</version>
                            </path>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok-mapstruct-binding</artifactId>
                                <version>0.2.0</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>
```

#### API Module POM (reward-portal-api/pom.xml)

```xml
<project>
    <parent>
        <groupId>com.rewardportal</groupId>
        <artifactId>reward-portal-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>reward-portal-api</artifactId>
    <packaging>jar</packaging>
    
    <dependencies>
        <dependency>
            <groupId>jakarta.validation</groupId>
            <artifactId>jakarta.validation-api</artifactId>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-annotations</artifactId>
        </dependency>
        <dependency>
            <groupId>io.swagger.core.v3</groupId>
            <artifactId>swagger-annotations</artifactId>
            <version>2.2.20</version>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.openapitools</groupId>
                <artifactId>openapi-generator-maven-plugin</artifactId>
                <version>${openapi-generator.version}</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>generate</goal>
                        </goals>
                        <configuration>
                            <inputSpec>${project.basedir}/src/main/resources/openapi.yaml</inputSpec>
                            <generatorName>spring</generatorName>
                            <apiPackage>com.rewardportal.api</apiPackage>
                            <modelPackage>com.rewardportal.api.model</modelPackage>
                            <generateApis>false</generateApis>
                            <generateModels>true</generateModels>
                            <generateSupportingFiles>false</generateSupportingFiles>
                            <configOptions>
                                <useJakartaEe>true</useJakartaEe>
                                <useBeanValidation>true</useBeanValidation>
                                <performBeanValidation>true</performBeanValidation>
                                <interfaceOnly>true</interfaceOnly>
                            </configOptions>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

#### Model Module POM (reward-portal-model/pom.xml)

```xml
<project>
    <parent>
        <groupId>com.rewardportal</groupId>
        <artifactId>reward-portal-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>reward-portal-model</artifactId>
    <packaging>jar</packaging>
    
    <dependencies>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

#### DB Adapter Module POM (reward-portal-db-adapter/pom.xml)

```xml
<project>
    <parent>
        <groupId>com.rewardportal</groupId>
        <artifactId>reward-portal-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>reward-portal-db-adapter</artifactId>
    <packaging>jar</packaging>
    
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

#### Management Module POM (reward-portal-management/pom.xml)

```xml
<project>
    <parent>
        <groupId>com.rewardportal</groupId>
        <artifactId>reward-portal-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>reward-portal-management</artifactId>
    <packaging>jar</packaging>
    
    <dependencies>
        <!-- Internal modules -->
        <dependency>
            <groupId>com.rewardportal</groupId>
            <artifactId>reward-portal-model</artifactId>
            <version>${project.version}</version>
        </dependency>
        <dependency>
            <groupId>com.rewardportal</groupId>
            <artifactId>reward-portal-db-adapter</artifactId>
            <version>${project.version}</version>
        </dependency>
        
        <!-- Spring Boot -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-tx</artifactId>
        </dependency>
        
        <!-- Security -->
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-crypto</artifactId>
        </dependency>
        
        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        
        <!-- MapStruct -->
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

#### Facade Module POM (reward-portal-facade/pom.xml)

```xml
<project>
    <parent>
        <groupId>com.rewardportal</groupId>
        <artifactId>reward-portal-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>reward-portal-facade</artifactId>
    <packaging>jar</packaging>
    
    <dependencies>
        <!-- Internal modules -->
        <dependency>
            <groupId>com.rewardportal</groupId>
            <artifactId>reward-portal-api</artifactId>
            <version>${project.version}</version>
        </dependency>
        <dependency>
            <groupId>com.rewardportal</groupId>
            <artifactId>reward-portal-model</artifactId>
            <version>${project.version}</version>
        </dependency>
        <dependency>
            <groupId>com.rewardportal</groupId>
            <artifactId>reward-portal-management</artifactId>
            <version>${project.version}</version>
        </dependency>
        
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- API Documentation -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.3.0</version>
        </dependency>
        
        <!-- MapStruct -->
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>net.jqwik</groupId>
            <artifactId>jqwik</artifactId>
            <version>${jqwik.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <mainClass>com.rewardportal.RewardPortalApplication</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

## Implementation Notes

### Migration Path

1. **Phase 1: Multi-Module Project Setup**
   - Create parent POM with module definitions
   - Set up reward-portal-api module with OpenAPI specification
   - Set up reward-portal-model module with DTO classes
   - Set up reward-portal-db-adapter module with entities and repositories
   - Set up reward-portal-management module with services
   - Set up reward-portal-facade module with controllers
   - Configure Maven compiler plugin with MapStruct annotation processing

2. **Phase 2: API Contract Definition**
   - Write OpenAPI 3.0 specification (openapi.yaml)
   - Configure OpenAPI Generator plugin to generate API models
   - Verify generated API models match requirements

3. **Phase 3: Database Layer (DB Adapter)**
   - Implement JPA entities (UserEntity, CategoryEntity, ItemEntity, etc.)
   - Implement Spring Data JPA repositories
   - Configure database connection and JPA properties
   - Test repository layer with H2 in-memory database

4. **Phase 4: Business Logic Layer (Management)**
   - Implement DTOs in model module
   - Implement MapStruct mappers for DTO↔Entity conversion
   - Implement service interfaces and implementations
   - Implement JWT token provider and security components
   - Implement transaction management
   - Write unit tests for services

5. **Phase 5: API Layer (Facade)**
   - Implement MapStruct mappers for API↔DTO conversion
   - Implement REST controllers
   - Implement global exception handler
   - Configure Spring Security with JWT filters
   - Configure CORS
   - Write integration tests for controllers

6. **Phase 6: Cross-Cutting Concerns**
   - Configure logging and monitoring
   - Add API documentation with SpringDoc
   - Configure actuator endpoints
   - Set up environment-specific configuration files

7. **Phase 7: Testing**
   - Write property-based tests for all properties
   - Write integration tests for end-to-end flows
   - Verify code coverage meets 80% threshold
   - Test MapStruct mappings

### MapStruct Implementation Guidelines

#### Facade Layer Mappers

Mappers in the facade module convert between API models (generated from OpenAPI) and DTOs:

```java
@Mapper(componentModel = "spring")
public interface CatalogApiMapper {
    // Convert DTO to API model for response
    CategoryResponse toApiModel(CategoryDTO dto);
    
    // Convert list of DTOs to list of API models
    List<CategoryResponse> toApiModelList(List<CategoryDTO> dtos);
    
    // Convert API model to DTO for request
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    CategoryDTO toDTO(CategoryRequest apiModel);
}
```

#### Management Layer Mappers

Mappers in the management module convert between DTOs and entities:

```java
@Mapper(componentModel = "spring")
public interface CategoryMapper {
    // Convert entity to DTO
    CategoryDTO toDTO(CategoryEntity entity);
    
    // Convert DTO to entity
    @Mapping(target = "items", ignore = true)
    CategoryEntity toEntity(CategoryDTO dto);
    
    // Update existing entity from DTO (for partial updates)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(CategoryDTO dto, @MappingTarget CategoryEntity entity);
}
```

### Database Migration Strategy

Since the database schema remains unchanged, no data migration is required. The new Spring Boot application will:
1. Connect to the existing PostgreSQL database
2. Use JPA entities that map to existing tables
3. Preserve all existing data and relationships
4. Maintain backward compatibility with existing data

### Module Build Order

Maven will build modules in the following order based on dependencies:
1. reward-portal-api (no dependencies)
2. reward-portal-model (no dependencies)
3. reward-portal-db-adapter (depends on model)
4. reward-portal-management (depends on model, db-adapter)
5. reward-portal-facade (depends on api, model, management)

### Deployment Considerations

- Use environment variables for all sensitive configuration (database credentials, JWT secret)
- Configure appropriate CORS origins for production frontend
- Enable HTTPS in production
- Configure appropriate logging levels for production
- Set up health check monitoring via actuator endpoints
- Consider using a secrets management service (AWS Secrets Manager, HashiCorp Vault) for production
- Package facade module as executable JAR with embedded Tomcat
- All other modules are library JARs included in the facade JAR

