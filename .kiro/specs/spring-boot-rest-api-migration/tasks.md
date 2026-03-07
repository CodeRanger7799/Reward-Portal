# Implementation Plan: Spring Boot REST API Migration

## Overview

This implementation plan converts the approved design into actionable coding tasks for migrating the Struts-based Reward Redemption Portal to a Spring Boot REST API. The implementation follows a 7-phase approach: Multi-Module Setup, API Contract, Database Layer, Business Logic, API Layer, Cross-Cutting Concerns, and Testing. Each task builds incrementally, with property-based tests integrated throughout to validate correctness properties early.

## Tasks

- [ ] 1. Multi-Module Maven Project Setup
  - [x] 1.1 Create parent POM with module definitions and dependency management
    - Create reward-portal-parent/pom.xml with Spring Boot 3.2.x parent
    - Define modules: api, model, db-adapter, management, facade
    - Configure dependency management for Spring Boot, MapStruct, Lombok, jqwik
    - Configure maven-compiler-plugin with MapStruct annotation processors
    - Set Java 17 as source/target version
    - _Requirements: 1.1, 1.3, 1.4_
  
  - [x] 1.2 Create API module structure with OpenAPI generator configuration
    - Create reward-portal-api/pom.xml with OpenAPI Generator plugin
    - Configure plugin to generate only models (not APIs) from openapi.yaml
    - Add dependencies: jakarta.validation-api, jackson-annotations, swagger-annotations
    - Set up package structure: com.rewardportal.api.model
    - _Requirements: 1.3, 10.1_
  
  - [x] 1.3 Create Model module with DTO classes
    - Create reward-portal-model/pom.xml with Lombok dependency
    - Implement UserDTO, CategoryDTO, ItemDTO, RedemptionDTO, LoginAttemptDTO, BankSystemDTO
    - Use Lombok @Data, @Builder annotations for boilerplate reduction
    - _Requirements: 2.3_
  
  - [x] 1.4 Create DB Adapter module structure
    - Create reward-portal-db-adapter/pom.xml
    - Add dependencies: spring-boot-starter-data-jpa, postgresql, lombok
    - Set up package structure: com.rewardportal.db.entity, com.rewardportal.db.repository
    - _Requirements: 1.3, 2.1, 2.2_
  
  - [x] 1.5 Create Management module structure
    - Create reward-portal-management/pom.xml
    - Add dependencies: model, db-adapter, spring-boot-starter, spring-security-core, jjwt, mapstruct
    - Set up package structure: service, impl, mapper, security, util
    - _Requirements: 1.3_
  
  - [x] 1.6 Create Facade module structure with Spring Boot application
    - Create reward-portal-facade/pom.xml
    - Add dependencies: api, model, management, spring-boot-starter-web, spring-boot-starter-security
    - Add dependencies: spring-boot-starter-validation, spring-boot-starter-actuator, springdoc-openapi
    - Add test dependencies: spring-boot-starter-test, h2, jqwik
    - Create main application class: RewardPortalApplication with @SpringBootApplication
    - Set up package structure: controller, mapper, exception, config
    - _Requirements: 1.1, 1.3, 1.5, 1.7_


- [ ] 2. API Contract Definition with OpenAPI
  - [x] 2.1 Write OpenAPI 3.0 specification for all endpoints
    - Create reward-portal-api/src/main/resources/openapi.yaml
    - Define schemas: LoginRequest, LoginResponse, CategoryResponse, ItemResponse, RedemptionRequest, RedemptionResponse
    - Define schemas: UserInfoResponse, RedemptionHistoryResponse, PointsUpdateRequest, PointsUpdateResponse, ErrorResponse
    - Define paths: /api/auth/login, /api/auth/logout, /api/categories, /api/categories/{categoryId}/items
    - Define paths: /api/items/{itemId}, /api/redemptions, /api/users/me, /api/users/me/redemptions, /api/bank/points
    - Add security schemes: Bearer JWT authentication, ApiKey authentication
    - Include validation constraints (minLength, required fields, format)
    - _Requirements: 3.2, 5.1, 5.2, 5.3, 6.1, 7.1, 7.5, 8.1, 10.1, 10.4_
  
  - [x] 2.2 Generate API models from OpenAPI specification
    - Run mvn clean compile on api module to trigger OpenAPI Generator
    - Verify generated models in target/generated-sources/openapi
    - Confirm models include validation annotations (@NotNull, @Size, etc.)
    - _Requirements: 10.1_

- [ ] 3. Database Layer Implementation (DB Adapter Module)
  - [x] 3.1 Implement JPA entities for all database tables
    - Create UserEntity with @Entity, @Table(name="users"), all fields mapped to existing columns
    - Create CategoryEntity with @Entity, @Table(name="categories"), @OneToMany relationship to items
    - Create ItemEntity with @Entity, @Table(name="items"), @ManyToOne relationship to category
    - Create RedemptionEntity with @Entity, @Table(name="redemptions"), relationships to user and item
    - Create LoginAttemptEntity with @Entity, @Table(name="login_attempts")
    - Create BankSystemEntity with @Entity, @Table(name="bank_systems")
    - Add @PrePersist and @PreUpdate lifecycle callbacks for timestamps
    - Use Lombok @Data, @NoArgsConstructor, @AllArgsConstructor
    - _Requirements: 2.3, 2.4, 2.5_
  
  - [x] 3.2 Implement Spring Data JPA repositories
    - Create UserRepository extending JpaRepository with findByUsername, findByUsernameWithBank methods
    - Create CategoryRepository with findAllByOrderByDisplayOrderAsc method
    - Create ItemRepository with findAvailableItemsByCategory, findByIdWithCategory methods
    - Create RedemptionRepository with findByUserIdOrderByRedeemedAtDesc, existsByTransactionId methods
    - Create LoginAttemptRepository with findFailedAttemptsSince method
    - Create BankSystemRepository with findByApiKey, findActiveByApiKey methods
    - Use @Query annotations for custom queries with JOIN FETCH for eager loading
    - _Requirements: 2.3, 4.1, 5.4, 5.5, 7.6, 8.2_
  
  - [x] 3.3 Configure database connection and JPA properties
    - Create application.yml in facade module with datasource configuration
    - Configure HikariCP connection pool (maximum-pool-size: 10, minimum-idle: 5)
    - Configure JPA properties: hibernate.ddl-auto=validate, dialect=PostgreSQLDialect
    - Add environment variable placeholders for DB_USERNAME, DB_PASSWORD
    - _Requirements: 2.1, 2.6, 2.7_
  
  - [x] 3.4 Write unit tests for repository layer
    - Create test configuration with H2 in-memory database (application-test.yml)
    - Test UserRepository.findByUsername with existing and non-existing users
    - Test CategoryRepository ordering by display_order
    - Test ItemRepository.findAvailableItemsByCategory filters available=true
    - Test RedemptionRepository pagination and ordering
    - _Requirements: 2.3, 5.4, 5.5_


- [ ] 4. Business Logic Layer Implementation (Management Module)
  - [x] 4.1 Implement MapStruct mappers for DTO↔Entity conversion
    - Create UserMapper with toDTO, toEntity, updateEntityFromDTO methods
    - Create CategoryMapper with toDTO, toEntity methods
    - Create ItemMapper with toDTO, toEntity methods, mapping nested category
    - Create RedemptionMapper with toDTO, toEntity methods, mapping nested user and item
    - Create LoginAttemptMapper with toDTO, toEntity methods
    - Create BankSystemMapper with toDTO, toEntity methods
    - Use @Mapper(componentModel = "spring") for Spring integration
    - Configure null value handling with @BeanMapping for partial updates
    - _Requirements: 2.3_
  
  - [x] 4.2 Implement JWT token provider
    - Create JwtTokenProvider class with generateToken, validateToken methods
    - Implement getUserIdFromToken, getUsernameFromToken methods
    - Use io.jsonwebtoken library for JWT operations
    - Configure token expiration to 30 minutes (1800 seconds)
    - Read JWT secret from configuration (spring.security.jwt.secret)
    - Include user ID and username in token claims
    - _Requirements: 3.3, 3.6, 3.8, 3.10_
  
  - [x] 4.3 Write property test for JWT token generation
    - **Property 2: Valid credentials produce valid JWT tokens**
    - **Validates: Requirements 3.3, 3.10, 3.8**
    - Generate random valid usernames and passwords using jqwik
    - Verify token contains correct user ID and username
    - Verify token expiration is 30 minutes
    - Run 100 iterations with @Property annotation
  
  - [x] 4.4 Implement AuthenticationService interface and implementation
    - Create AuthenticationService interface with authenticate, recordLoginAttempt methods
    - Create AuthenticationServiceImpl with @Service annotation
    - Implement authenticate method: validate credentials, check account lock, generate JWT
    - Implement recordLoginAttempt method: save login attempt to database
    - Implement shouldLockAccount method: check for 5 failed attempts in 15 minutes
    - Implement lockAccount method: set account_locked=true, lock_until=now+30min
    - Implement isAccountLocked method: check lock_until > now
    - Use BCryptPasswordEncoder for password validation
    - Throw AccountLockedException if account is locked
    - Throw BadCredentialsException if credentials are invalid
    - _Requirements: 3.2, 3.3, 3.4, 3.5, 4.1, 4.2, 4.3, 4.4, 4.5, 4.6_
  
  - [x] 4.5 Write property test for authentication
    - **Property 3: Invalid credentials are rejected**
    - **Validates: Requirements 3.4**
    - Generate random invalid credentials using jqwik
    - Verify authentication returns 401 Unauthorized
    - Run 100 iterations
  
  - [x] 4.6 Write property test for login attempt recording
    - **Property 4: Login attempts are recorded**
    - **Validates: Requirements 4.1**
    - Generate random login attempts (success/failure) using jqwik
    - Verify each attempt creates a record in login_attempts table
    - Verify record includes username, success status, IP address, timestamp
    - Run 100 iterations
  
  - [x] 4.7 Write property test for account lockout
    - **Property 5: Account lockout after failed attempts**
    - **Validates: Requirements 4.2, 4.3, 4.4, 4.5, 4.7**
    - Simulate 5 consecutive failed login attempts
    - Verify account is locked with lock_until set to 30 minutes from lock time
    - Verify subsequent login attempts return 403 Forbidden
    - Verify account unlocks after lock_until expires
    - Run 100 iterations
  
  - [x] 4.8 Write property test for failed attempt reset
    - **Property 6: Successful login resets failed attempts**
    - **Validates: Requirements 4.6**
    - Create account with previous failed attempts
    - Perform successful login
    - Verify failed attempt counter is reset to zero
    - Run 100 iterations


  - [x] 4.9 Implement CatalogService interface and implementation
    - Create CatalogService interface with getAllCategories, getItemsByCategory, getItemById methods
    - Create CatalogServiceImpl with @Service annotation
    - Implement getAllCategories: fetch all categories ordered by display_order
    - Implement getItemsByCategory: fetch available items for category, throw ResourceNotFoundException if category not found
    - Implement getItemById: fetch item with category, throw ResourceNotFoundException if not found
    - Use MapStruct mappers to convert entities to DTOs
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 5.8_
  
  - [x] 4.10 Write property test for category ordering
    - **Property 7: Categories are ordered by display order**
    - **Validates: Requirements 5.4**
    - Create random categories with different display_order values
    - Verify getAllCategories returns categories in ascending display_order
    - Run 100 iterations
  
  - [x] 4.11 Write property test for available items filter
    - **Property 8: Only available items are returned**
    - **Validates: Requirements 5.5**
    - Create mix of available and unavailable items
    - Verify getItemsByCategory only returns items with available=true
    - Run 100 iterations
  
  - [x] 4.12 Write property test for item response fields
    - **Property 9: Item responses contain required fields**
    - **Validates: Requirements 5.6**
    - Generate random items with all required fields
    - Verify response includes id, name, description, imageUrl, pointsRequired, category info
    - Run 100 iterations
  
  - [x] 4.13 Implement RedemptionService interface and implementation
    - Create RedemptionService interface with redeemItem, generateTransactionId, getRedemptionHistory methods
    - Create RedemptionServiceImpl with @Service, @Transactional annotations
    - Implement redeemItem: verify sufficient points, deduct points, create redemption record
    - Throw InsufficientPointsException if points < item.pointsRequired
    - Throw ResourceNotFoundException if item not found or not available
    - Implement generateTransactionId: format "TXN" + YYYYMMDDHHmmssSSS + random digits
    - Implement getRedemptionHistory: fetch paginated redemptions ordered by redeemedAt desc
    - Use @Transactional to ensure atomicity
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 6.9, 7.5, 7.6, 7.8_
  
  - [ ] 4.14 Write property test for sufficient points check
    - **Property 11: Sufficient points check**
    - **Validates: Requirements 6.2**
    - Generate random user points and item costs
    - Verify redemption only proceeds when user points >= item cost
    - Run 100 iterations
  
  - [ ] 4.15 Write property test for insufficient points rejection
    - **Property 12: Insufficient points rejection**
    - **Validates: Requirements 6.3**
    - Create scenarios where user points < item cost
    - Verify API returns 400 Bad Request
    - Verify user balance is not modified
    - Run 100 iterations
  
  - [ ] 4.16 Write property test for successful redemption state update
    - **Property 13: Successful redemption updates state**
    - **Validates: Requirements 6.4, 6.5, 6.6**
    - Generate random successful redemptions
    - Verify points are deducted from user balance
    - Verify redemption record is created with unique transaction ID
    - Verify response includes remaining points
    - Run 100 iterations
  
  - [ ] 4.17 Write property test for transaction ID format
    - **Property 14: Transaction ID format**
    - **Validates: Requirements 6.7**
    - Generate multiple transaction IDs
    - Verify format matches "TXN" + YYYYMMDDHHmmssSSS + random digits
    - Verify uniqueness across iterations
    - Run 100 iterations
  
  - [ ] 4.18 Write property test for redemption atomicity
    - **Property 15: Redemption atomicity**
    - **Validates: Requirements 6.8, 6.9**
    - Simulate database failures during redemption
    - Verify all changes are rolled back on failure
    - Verify API returns 500 Internal Server Error
    - Run 100 iterations


  - [x] 4.19 Implement UserService interface and implementation
    - Create UserService interface with getUserInfo, updateLastLogin methods
    - Create UserServiceImpl with @Service annotation
    - Implement getUserInfo: fetch user with bank system, throw ResourceNotFoundException if not found
    - Implement updateLastLogin: update last_login_at timestamp
    - Use MapStruct mapper to convert entity to DTO
    - _Requirements: 7.1, 7.2, 7.3, 7.4_
  
  - [ ] 4.20 Write property test for user info response completeness
    - **Property 16: User info response completeness**
    - **Validates: Requirements 7.2, 7.3, 7.4**
    - Generate random user data
    - Verify response includes userId, username, rewardPoints, accountLocked, lastLoginAt, bankName
    - Run 100 iterations
  
  - [ ] 4.21 Write property test for redemption history pagination
    - **Property 17: Redemption history pagination**
    - **Validates: Requirements 7.6, 7.8**
    - Generate random redemption history with various page/size parameters
    - Verify pagination returns correct page and size
    - Verify redemptions are sorted in descending order by redeemedAt
    - Run 100 iterations
  
  - [x] 4.22 Implement BankIntegrationService interface and implementation
    - Create BankIntegrationService interface with updateUserPoints, validateApiKey methods
    - Create BankIntegrationServiceImpl with @Service, @Transactional annotations
    - Implement updateUserPoints: validate user exists, add points to balance, log operation
    - Throw ResourceNotFoundException if user or bank system not found
    - Throw IllegalArgumentException if points are negative
    - Implement validateApiKey: check API key exists and bank system is active
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6, 8.7, 8.8_
  
  - [ ] 4.23 Write property test for bank API key authentication
    - **Property 18: Bank API key authentication**
    - **Validates: Requirements 8.2, 8.7**
    - Generate random API keys (valid and invalid)
    - Verify only valid, active API keys are accepted
    - Run 100 iterations
  
  - [ ] 4.24 Write property test for valid bank requests
    - **Property 19: Valid bank requests update points**
    - **Validates: Requirements 8.3**
    - Generate random valid bank requests with positive points
    - Verify user points balance is updated correctly
    - Run 100 iterations
  
  - [ ] 4.25 Write property test for invalid bank API key rejection
    - **Property 20: Invalid bank API key rejection**
    - **Validates: Requirements 8.4**
    - Generate random invalid API keys
    - Verify API returns 401 Unauthorized
    - Verify no data is modified
    - Run 100 iterations
  
  - [ ] 4.26 Write property test for negative points rejection
    - **Property 21: Negative points rejection**
    - **Validates: Requirements 8.5**
    - Generate bank requests with negative points values
    - Verify API returns 400 Bad Request
    - Verify no data is modified
    - Run 100 iterations
  
  - [ ] 4.27 Write property test for non-existent user rejection
    - **Property 22: Non-existent user rejection**
    - **Validates: Requirements 8.6**
    - Generate bank requests for non-existent users
    - Verify API returns 404 Not Found
    - Run 100 iterations

- [ ] 5. Checkpoint - Ensure all service layer tests pass
  - Ensure all tests pass, ask the user if questions arise.


- [ ] 6. API Layer Implementation (Facade Module)
  - [x] 6.1 Implement MapStruct mappers for API↔DTO conversion
    - Create AuthApiMapper with toDTO (LoginRequest→UserDTO), toApiModel (UserDTO+token→LoginResponse)
    - Create CatalogApiMapper with toApiModel methods for CategoryResponse, ItemResponse (from DTOs)
    - Create RedemptionApiMapper with toDTO (RedemptionRequest→DTO), toApiModel (DTO→RedemptionResponse)
    - Create UserApiMapper with toApiModel methods for UserInfoResponse, RedemptionHistoryResponse
    - Create BankApiMapper with toDTO (PointsUpdateRequest→DTO), toApiModel (DTO→PointsUpdateResponse)
    - Use @Mapper(componentModel = "spring") for Spring integration
    - _Requirements: 3.2, 5.1, 5.2, 5.3, 6.1, 7.1, 7.5, 8.1_
  
  - [x] 6.2 Implement custom exception classes
    - Create ResourceNotFoundException extending RuntimeException
    - Create InsufficientPointsException extending RuntimeException
    - Create AccountLockedException extending RuntimeException
    - _Requirements: 5.7, 5.8, 6.3, 4.3_
  
  - [x] 6.3 Implement GlobalExceptionHandler with @RestControllerAdvice
    - Create GlobalExceptionHandler class with @RestControllerAdvice annotation
    - Implement handleResourceNotFound: return 404 with ErrorResponse
    - Implement handleInsufficientPoints: return 400 with ErrorResponse
    - Implement handleAccountLocked: return 403 with ErrorResponse
    - Implement handleValidationErrors: return 400 with field-level errors
    - Implement handleBadCredentials: return 401 with ErrorResponse
    - Implement handleGenericException: return 500 with sanitized message, log full stack trace
    - ErrorResponse format: timestamp, status, error, message, path
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6, 9.7, 9.8_
  
  - [ ] 6.4 Write property test for error response format
    - **Property 23: Error response format**
    - **Validates: Requirements 9.1**
    - Generate various error scenarios
    - Verify all error responses include timestamp, status, error, message, path
    - Run 100 iterations
  
  - [ ] 6.5 Write property test for validation error details
    - **Property 24: Validation error details**
    - **Validates: Requirements 9.2**
    - Generate requests with validation failures
    - Verify API returns 400 with field-level error details
    - Run 100 iterations
  
  - [ ] 6.6 Write property test for HTTP status code consistency
    - **Property 25: HTTP status code consistency**
    - **Validates: Requirements 9.3, 9.4, 9.5, 9.6**
    - Generate various error scenarios (not found, auth failure, internal error)
    - Verify correct HTTP status codes: 404, 401, 403, 500
    - Run 100 iterations
  
  - [ ] 6.7 Write property test for sensitive information in errors
    - **Property 26: No sensitive information in errors**
    - **Validates: Requirements 9.8**
    - Generate various error scenarios
    - Verify error messages do not expose database details, internal paths, security config
    - Run 100 iterations
  
  - [x] 6.8 Implement AuthController
    - Create AuthController with @RestController, @RequestMapping("/api/auth")
    - Implement POST /api/auth/login endpoint
    - Accept LoginRequest (API model), convert to DTO using AuthApiMapper
    - Call AuthenticationService.authenticate, handle exceptions
    - Convert response DTO to LoginResponse API model
    - Implement POST /api/auth/logout endpoint (returns success message)
    - Add @Valid annotation for request validation
    - _Requirements: 3.2, 3.3, 3.4, 3.9_
  
  - [x] 6.9 Implement CatalogController
    - Create CatalogController with @RestController, @RequestMapping("/api")
    - Implement GET /api/categories endpoint
    - Implement GET /api/categories/{categoryId}/items endpoint
    - Implement GET /api/items/{itemId} endpoint
    - Use CatalogApiMapper to convert DTOs to API models
    - Add @PreAuthorize for authentication requirement
    - _Requirements: 5.1, 5.2, 5.3, 5.9_
  
  - [x] 6.10 Implement RedemptionController
    - Create RedemptionController with @RestController, @RequestMapping("/api/redemptions")
    - Implement POST /api/redemptions endpoint
    - Accept RedemptionRequest, convert to DTO using RedemptionApiMapper
    - Extract user ID from SecurityContext (authenticated user)
    - Call RedemptionService.redeemItem, handle exceptions
    - Return 201 Created with RedemptionResponse
    - Add @PreAuthorize for authentication requirement
    - _Requirements: 6.1, 6.10_


  - [x] 6.11 Implement UserController
    - Create UserController with @RestController, @RequestMapping("/api/users")
    - Implement GET /api/users/me endpoint
    - Extract user ID from SecurityContext
    - Call UserService.getUserInfo, convert to UserInfoResponse using UserApiMapper
    - Implement GET /api/users/me/redemptions endpoint with pagination
    - Accept page and size query parameters (default: page=0, size=10)
    - Call RedemptionService.getRedemptionHistory, convert to API model
    - Add @PreAuthorize for authentication requirement
    - _Requirements: 7.1, 7.5, 7.7, 7.9_
  
  - [x] 6.12 Implement BankController
    - Create BankController with @RestController, @RequestMapping("/api/bank")
    - Implement POST /api/bank/points endpoint
    - Accept PointsUpdateRequest, convert to DTO using BankApiMapper
    - Call BankIntegrationService.updateUserPoints, handle exceptions
    - Return PointsUpdateResponse with previous balance, points added, new balance
    - Add @PreAuthorize("hasRole('BANK_SYSTEM')") for bank authentication
    - _Requirements: 8.1_
  
  - [x] 6.13 Implement JWT authentication filter
    - Create JwtAuthenticationFilter extending OncePerRequestFilter
    - Extract JWT token from Authorization header (Bearer scheme)
    - Validate token using JwtTokenProvider
    - Extract user ID and username from token
    - Set authentication in SecurityContext with user details
    - Handle token validation failures gracefully
    - _Requirements: 3.6, 3.7_
  
  - [x] 6.14 Implement Bank API key authentication filter
    - Create BankApiKeyAuthenticationFilter extending OncePerRequestFilter
    - Extract API key from Authorization header (ApiKey scheme)
    - Validate API key using BankIntegrationService.validateApiKey
    - Set authentication in SecurityContext with ROLE_BANK_SYSTEM
    - Only apply filter to /api/bank/** endpoints
    - _Requirements: 8.2, 8.7_
  
  - [x] 6.15 Configure Spring Security
    - Create SecurityConfig class with @Configuration, @EnableWebSecurity
    - Configure SecurityFilterChain with CSRF disabled, CORS enabled
    - Set session management to STATELESS
    - Configure authorization: /api/auth/login permitAll, /api/bank/** requires ROLE_BANK_SYSTEM
    - Configure authorization: /api/** requires authentication, /swagger-ui/** permitAll
    - Add JwtAuthenticationFilter before UsernamePasswordAuthenticationFilter
    - Add BankApiKeyAuthenticationFilter before JwtAuthenticationFilter
    - Configure BCryptPasswordEncoder bean
    - _Requirements: 3.1, 3.6_
  
  - [ ] 6.16 Write property test for protected endpoints authentication
    - **Property 1: Protected endpoints require valid JWT authentication**
    - **Validates: Requirements 3.6, 5.9, 6.10, 7.9**
    - Generate requests to protected endpoints without JWT token
    - Verify API returns 401 Unauthorized
    - Generate requests with expired tokens
    - Verify API returns 401 Unauthorized
    - Run 100 iterations
  
  - [ ] 6.17 Write property test for invalid resource IDs
    - **Property 10: Invalid resource IDs return 404**
    - **Validates: Requirements 5.7, 5.8**
    - Generate requests with invalid categoryId and itemId
    - Verify API returns 404 Not Found
    - Run 100 iterations

- [ ] 7. Checkpoint - Ensure all controller integration tests pass
  - Ensure all tests pass, ask the user if questions arise.


- [ ] 8. Cross-Cutting Concerns and Configuration
  - [x] 8.1 Configure CORS
    - Create CorsConfig class with @Configuration annotation
    - Create @ConfigurationProperties class for CORS settings
    - Configure CorsConfigurationSource bean
    - Set allowed origins: http://localhost:3000, http://localhost:5173 (development)
    - Set allowed methods: GET, POST, PUT, DELETE, OPTIONS
    - Set allowed headers: Content-Type, Authorization
    - Set exposed headers: Authorization
    - Enable credentials support
    - Register CORS configuration for /** pattern
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6, 11.7_
  
  - [ ] 8.2 Write property test for CORS headers
    - **Property 27: CORS headers for allowed origins**
    - **Validates: Requirements 11.1, 11.3, 11.4, 11.5**
    - Generate requests from configured allowed origins
    - Verify response includes appropriate CORS headers
    - Run 100 iterations
  
  - [ ] 8.3 Write property test for CORS preflight
    - **Property 28: CORS preflight support**
    - **Validates: Requirements 11.6**
    - Generate OPTIONS preflight requests to API endpoints
    - Verify API returns 200 OK with CORS headers
    - Verify headers indicate allowed methods and headers
    - Run 100 iterations
  
  - [x] 8.2 Configure OpenAPI documentation
    - Create OpenApiConfig class with @Configuration annotation
    - Configure OpenAPI bean with API info (title, version, description, contact)
    - Add security scheme for Bearer JWT authentication
    - Configure Swagger UI to include Authorization header input
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 10.6, 10.7_
  
  - [x] 8.3 Configure logging
    - Update application.yml with logging configuration
    - Set root level to INFO, com.rewardportal to DEBUG
    - Configure console pattern with timestamp
    - Create application-prod.yml with production logging (root: WARN, app: INFO)
    - Configure file logging for production: /var/log/reward-portal/application.log
    - Set log file rotation: max-size=10MB, max-history=30
    - _Requirements: 1.8, 12.1, 12.2, 12.3_
  
  - [x] 8.4 Configure actuator endpoints
    - Update application.yml to expose health, metrics, info endpoints
    - Configure health endpoint to show details
    - Ensure actuator endpoints are accessible without authentication
    - _Requirements: 1.7_
  
  - [x] 8.5 Create environment-specific configuration files
    - Create application-dev.yml with development settings
    - Create application-prod.yml with production settings
    - Use environment variables for sensitive data: DATABASE_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET
    - Configure different connection pool sizes: dev (10), prod (20)
    - Configure error details: dev (include all), prod (minimal)
    - _Requirements: 1.6, 2.8_
  
  - [x] 8.6 Configure transaction management
    - Verify @EnableTransactionManagement is enabled (auto-configured by Spring Boot)
    - Ensure all service methods that modify data have @Transactional annotation
    - Configure transaction isolation level for redemption operations
    - _Requirements: 6.8, 6.9_


- [x] 9. Integration Testing and Validation
  - [x] 9.1 Write integration test for authentication flow
    - Test POST /api/auth/login with valid credentials returns JWT token
    - Test POST /api/auth/login with invalid credentials returns 401
    - Test POST /api/auth/login with locked account returns 403
    - Test JWT token expiration after 30 minutes
    - Use MockMvc and H2 in-memory database
    - _Requirements: 3.2, 3.3, 3.4, 3.7, 3.8_
  
  - [x] 9.2 Write integration test for catalog browsing flow
    - Test GET /api/categories returns ordered categories
    - Test GET /api/categories/{categoryId}/items returns available items
    - Test GET /api/items/{itemId} returns item details
    - Test authentication requirement for all endpoints
    - Test 404 for invalid IDs
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 5.8, 5.9_
  
  - [x] 9.3 Write integration test for redemption flow
    - Test POST /api/redemptions with sufficient points returns 201
    - Test POST /api/redemptions with insufficient points returns 400
    - Test POST /api/redemptions with invalid item returns 404
    - Test transaction atomicity with database failure simulation
    - Test transaction ID format and uniqueness
    - Verify points deduction and redemption record creation
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 6.9_
  
  - [x] 9.4 Write integration test for user dashboard flow
    - Test GET /api/users/me returns complete user information
    - Test GET /api/users/me/redemptions returns paginated history
    - Test pagination parameters (page, size)
    - Test redemption ordering by redeemedAt desc
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 7.8_
  
  - [x] 9.5 Write integration test for bank integration flow
    - Test POST /api/bank/points with valid API key updates points
    - Test POST /api/bank/points with invalid API key returns 401
    - Test POST /api/bank/points with negative points returns 400
    - Test POST /api/bank/points with non-existent user returns 404
    - Test bank system active status validation
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6, 8.7_
  
  - [x] 9.6 Write integration test for account lockout flow
    - Test 5 consecutive failed login attempts lock account
    - Test locked account rejects login with 403
    - Test account unlocks after 30 minutes
    - Test successful login resets failed attempt counter
    - Test login attempts are recorded in database
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6, 4.7_
  
  - [x] 9.7 Write integration test for error handling
    - Test error response format for all error types
    - Test validation errors include field-level details
    - Test HTTP status codes for different error scenarios
    - Test sensitive information is not exposed in errors
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6, 9.7, 9.8_
  
  - [x] 9.8 Write integration test for CORS configuration
    - Test CORS headers for allowed origins
    - Test CORS preflight OPTIONS requests
    - Test CORS headers include allowed methods and headers
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6_
  
  - [x] 9.9 Write integration test for security configuration
    - Test protected endpoints require authentication
    - Test bank endpoints require ROLE_BANK_SYSTEM
    - Test public endpoints (login, swagger, actuator) are accessible
    - Test JWT filter validates and sets SecurityContext
    - Test API key filter validates and sets SecurityContext
    - _Requirements: 3.1, 3.6, 8.2_
  
  - [x] 9.10 Write integration test for MapStruct conversions
    - Test API model to DTO conversions (facade mappers)
    - Test DTO to entity conversions (management mappers)
    - Test entity to DTO conversions (management mappers)
    - Test nested object mappings (item with category)
    - Test partial update mappings (updateEntityFromDTO)
    - Verify all fields are correctly mapped
    - _Requirements: 2.3_

- [x] 10. Final checkpoint and build verification
  - Run mvn clean install on parent POM to build all modules
  - Verify all unit tests pass (minimum 80% code coverage)
  - Verify all property-based tests pass (100 iterations each)
  - Verify all integration tests pass
  - Verify OpenAPI specification is generated correctly
  - Verify API models are generated from OpenAPI spec
  - Verify MapStruct mappers are generated correctly
  - Test application startup with PostgreSQL database
  - Verify actuator health endpoint returns UP status
  - Verify Swagger UI is accessible at /swagger-ui.html
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation at key milestones
- Property tests validate universal correctness properties with 100 iterations
- Integration tests validate end-to-end flows with MockMvc and H2
- All MapStruct mappers are generated at compile time via annotation processing
- The facade module is the executable Spring Boot application (JAR with embedded Tomcat)
- All other modules are library JARs included in the facade module dependencies
