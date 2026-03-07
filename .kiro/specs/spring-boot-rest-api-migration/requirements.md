# Requirements Document

## Introduction

This document specifies the requirements for migrating the existing Struts-based Reward Redemption Portal to a modern Spring Boot REST API architecture. The migration is iso-functional, meaning all existing functionality must be preserved while modernizing the technology stack. This phase focuses on the backend REST API implementation using Spring Boot, replacing Struts actions with RESTful endpoints, and migrating from Apache Shiro to Spring Security.

The existing application provides reward point management, catalog browsing, item redemption, and user authentication. The new Spring Boot API will expose these capabilities through RESTful endpoints to support a future React frontend.

## Glossary

- **API**: The Spring Boot REST API application
- **Legacy_System**: The existing Struts-based reward portal application
- **User**: An authenticated end-user with reward points
- **Admin**: A system administrator with elevated privileges
- **Bank_System**: An external banking system that integrates with the API
- **Catalog**: The collection of reward items available for redemption
- **Item**: A reward item that can be redeemed using points
- **Category**: A grouping of related reward items
- **Redemption**: A transaction where a user exchanges points for an item
- **Transaction_ID**: A unique identifier for a redemption transaction
- **Session**: An authenticated user's active connection to the API
- **JWT_Token**: JSON Web Token used for stateless authentication
- **Points_Balance**: The current reward points available to a user
- **Account_Lockout**: Temporary suspension of login access after failed attempts
- **Database_Schema**: The existing PostgreSQL database structure

## Requirements

### Requirement 1: Spring Boot Application Bootstrap

**User Story:** As a developer, I want a properly configured Spring Boot application, so that I can build REST APIs with modern Java standards.

#### Acceptance Criteria

1. THE API SHALL use Spring Boot version 3.x or higher
2. THE API SHALL use Java 17 or higher as the runtime
3. THE API SHALL include Spring Web, Spring Data JPA, and Spring Security dependencies
4. THE API SHALL use Maven as the build tool
5. THE API SHALL expose REST endpoints on port 8080 by default
6. THE API SHALL support externalized configuration via application.properties or application.yml
7. THE API SHALL include actuator endpoints for health monitoring
8. THE API SHALL log application events using SLF4J with Logback

### Requirement 2: Database Integration

**User Story:** As a developer, I want to maintain the existing database schema, so that data migration is not required.

#### Acceptance Criteria

1. THE API SHALL connect to the existing PostgreSQL database
2. THE API SHALL use Spring Data JPA with Hibernate as the ORM provider
3. THE API SHALL map all existing database tables to JPA entities (users, items, categories, redemptions, login_attempts, bank_systems)
4. THE API SHALL preserve all existing table relationships and constraints
5. THE API SHALL use the existing column names and data types
6. WHEN the API starts, THE API SHALL validate the database schema matches entity mappings
7. THE API SHALL support database connection pooling via HikariCP
8. THE API SHALL handle database connection failures gracefully with appropriate error messages

### Requirement 3: User Authentication and Authorization

**User Story:** As a user, I want to securely authenticate with my credentials, so that I can access my reward account.

#### Acceptance Criteria

1. THE API SHALL replace Apache Shiro with Spring Security
2. THE API SHALL provide a POST /api/auth/login endpoint accepting username and password
3. WHEN valid credentials are provided, THE API SHALL return a JWT_Token with user information
4. WHEN invalid credentials are provided, THE API SHALL return HTTP 401 Unauthorized
5. THE API SHALL hash passwords using BCrypt algorithm
6. THE API SHALL validate JWT_Token on all protected endpoints
7. WHEN a JWT_Token is expired, THE API SHALL return HTTP 401 Unauthorized
8. THE API SHALL set JWT_Token expiration to 30 minutes
9. THE API SHALL provide a POST /api/auth/logout endpoint to invalidate tokens
10. THE API SHALL include user ID and username in the JWT_Token payload

### Requirement 4: Account Lockout Protection

**User Story:** As a security administrator, I want accounts to lock after failed login attempts, so that brute force attacks are prevented.

#### Acceptance Criteria

1. THE API SHALL record all login attempts in the login_attempts table
2. WHEN a user has 5 consecutive failed login attempts within 15 minutes, THE API SHALL lock the account
3. WHILE an account is locked, THE API SHALL reject login attempts with HTTP 403 Forbidden
4. WHEN an account is locked, THE API SHALL set lock_until timestamp to 30 minutes from lock time
5. WHEN lock_until timestamp has passed, THE API SHALL automatically unlock the account
6. WHEN a successful login occurs, THE API SHALL reset the failed attempt counter to zero
7. THE API SHALL include lockout status in authentication error responses

### Requirement 5: Catalog Browsing REST API

**User Story:** As a user, I want to browse reward items by category, so that I can find items to redeem.

#### Acceptance Criteria

1. THE API SHALL provide a GET /api/categories endpoint returning all categories
2. THE API SHALL provide a GET /api/categories/{categoryId}/items endpoint returning items for a category
3. THE API SHALL provide a GET /api/items/{itemId} endpoint returning item details
4. THE API SHALL return category display_order in ascending order
5. THE API SHALL only return items where available equals true
6. THE API SHALL include item fields: id, name, description, image_url, points_required, category information
7. WHEN an invalid categoryId is requested, THE API SHALL return HTTP 404 Not Found
8. WHEN an invalid itemId is requested, THE API SHALL return HTTP 404 Not Found
9. THE API SHALL require authentication for all catalog endpoints

### Requirement 6: Item Redemption REST API

**User Story:** As a user, I want to redeem reward items using my points, so that I can receive rewards.

#### Acceptance Criteria

1. THE API SHALL provide a POST /api/redemptions endpoint accepting itemId
2. WHEN a redemption is requested, THE API SHALL verify the user has sufficient points
3. IF points are insufficient, THEN THE API SHALL return HTTP 400 Bad Request with error message
4. WHEN a redemption is successful, THE API SHALL deduct points from the user's balance
5. WHEN a redemption is successful, THE API SHALL create a redemption record with a unique Transaction_ID
6. WHEN a redemption is successful, THE API SHALL return HTTP 201 Created with redemption details
7. THE API SHALL generate Transaction_ID in format "TXN" followed by timestamp and random digits
8. THE API SHALL execute redemption as an atomic database transaction
9. IF the database transaction fails, THEN THE API SHALL rollback all changes and return HTTP 500 Internal Server Error
10. THE API SHALL require authentication for redemption endpoints

### Requirement 7: User Dashboard REST API

**User Story:** As a user, I want to view my points balance and recent activity, so that I can track my rewards.

#### Acceptance Criteria

1. THE API SHALL provide a GET /api/users/me endpoint returning current user information
2. THE API SHALL include Points_Balance in the user information response
3. THE API SHALL include account status (locked/unlocked) in the user information response
4. THE API SHALL include last_login_at timestamp in the user information response
5. THE API SHALL provide a GET /api/users/me/redemptions endpoint returning redemption history
6. THE API SHALL support pagination for redemption history with page and size query parameters
7. THE API SHALL default to page 0 and size 10 for redemption history
8. THE API SHALL return redemptions in descending order by redeemed_at timestamp
9. THE API SHALL require authentication for dashboard endpoints

### Requirement 8: Bank System Integration API

**User Story:** As a Bank_System, I want to update user reward points via API, so that points can be credited from external systems.

#### Acceptance Criteria

1. THE API SHALL provide a POST /api/bank/points endpoint accepting userId, points, and bankSystemId
2. THE API SHALL authenticate Bank_System requests using API key in Authorization header
3. WHEN a valid API key is provided, THE API SHALL update the user's Points_Balance
4. WHEN an invalid API key is provided, THE API SHALL return HTTP 401 Unauthorized
5. WHEN a negative points value is provided, THE API SHALL return HTTP 400 Bad Request
6. WHEN the user does not exist, THE API SHALL return HTTP 404 Not Found
7. THE API SHALL validate the Bank_System is active before processing requests
8. THE API SHALL log all points update operations with timestamp and Bank_System identifier

### Requirement 9: Error Handling and Validation

**User Story:** As a developer, I want consistent error responses, so that API consumers can handle errors predictably.

#### Acceptance Criteria

1. THE API SHALL return error responses in JSON format with fields: timestamp, status, error, message, path
2. WHEN validation fails, THE API SHALL return HTTP 400 Bad Request with field-level error details
3. WHEN a resource is not found, THE API SHALL return HTTP 404 Not Found
4. WHEN authentication fails, THE API SHALL return HTTP 401 Unauthorized
5. WHEN authorization fails, THE API SHALL return HTTP 403 Forbidden
6. WHEN an internal error occurs, THE API SHALL return HTTP 500 Internal Server Error
7. THE API SHALL log all errors with stack traces for debugging
8. THE API SHALL not expose sensitive information in error messages

### Requirement 10: API Documentation

**User Story:** As a frontend developer, I want comprehensive API documentation, so that I can integrate with the REST API.

#### Acceptance Criteria

1. THE API SHALL generate OpenAPI 3.0 specification using SpringDoc
2. THE API SHALL expose Swagger UI at /swagger-ui.html
3. THE API SHALL expose OpenAPI JSON specification at /v3/api-docs
4. THE API SHALL document all endpoints with descriptions, parameters, request bodies, and response schemas
5. THE API SHALL include authentication requirements in the documentation
6. THE API SHALL provide example requests and responses for each endpoint
7. THE API SHALL document all error response codes and their meanings

### Requirement 11: CORS Configuration

**User Story:** As a frontend developer, I want to call the API from a React application, so that I can build the user interface.

#### Acceptance Criteria

1. THE API SHALL enable CORS for configured origins
2. THE API SHALL allow origins http://localhost:3000 and http://localhost:5173 in development
3. THE API SHALL allow HTTP methods: GET, POST, PUT, DELETE, OPTIONS
4. THE API SHALL allow headers: Content-Type, Authorization
5. THE API SHALL expose headers: Authorization
6. THE API SHALL support preflight OPTIONS requests
7. WHERE production deployment, THE API SHALL restrict CORS origins to production frontend URLs

### Requirement 12: Logging and Monitoring

**User Story:** As a system administrator, I want comprehensive logging, so that I can troubleshoot issues and monitor system health.

#### Acceptance Criteria

1. THE API SHALL log all HTTP requests with method, path, status code, and duration
2. THE API SHALL log authentication events (success and failure)
3. THE API SHALL log redemption transactions with user ID, item ID, and Transaction_ID
4. THE API SHALL log database errors with full stack traces
5. THE API SHALL use different log levels: ERROR, WARN, INFO, DEBUG
6. THE API SHALL write logs to console in development environment
7. WHERE production deployment, THE API SHALL write logs to rotating files
8. THE API SHALL expose /actuator/health endpoint for health checks
9. THE API SHALL expose /actuator/metrics endpoint for performance metrics

### Requirement 13: Testing Requirements

**User Story:** As a developer, I want comprehensive tests, so that I can verify the API works correctly and prevent regressions.

#### Acceptance Criteria

1. THE API SHALL include unit tests for all service layer methods
2. THE API SHALL include integration tests for all REST endpoints
3. THE API SHALL use an in-memory H2 database for integration tests
4. THE API SHALL achieve minimum 80% code coverage for service and controller layers
5. THE API SHALL include tests for authentication and authorization flows
6. THE API SHALL include tests for error handling scenarios
7. THE API SHALL include tests for redemption transaction rollback
8. THE API SHALL use JUnit 5 as the testing framework
9. THE API SHALL use MockMvc for controller integration tests
10. THE API SHALL use Mockito for mocking dependencies in unit tests

### Requirement 14: Configuration Management

**User Story:** As a DevOps engineer, I want externalized configuration, so that I can deploy the API to different environments without code changes.

#### Acceptance Criteria

1. THE API SHALL support environment-specific configuration files (application-dev.yml, application-prod.yml)
2. THE API SHALL externalize database connection properties (URL, username, password)
3. THE API SHALL externalize JWT secret key and expiration time
4. THE API SHALL externalize CORS allowed origins
5. THE API SHALL externalize logging levels per package
6. THE API SHALL support environment variables for sensitive configuration
7. THE API SHALL validate required configuration properties at startup
8. IF required configuration is missing, THEN THE API SHALL fail to start with a clear error message

### Requirement 15: Migration Compatibility

**User Story:** As a project manager, I want the new API to be iso-functional with the Legacy_System, so that no features are lost during migration.

#### Acceptance Criteria

1. THE API SHALL support all user operations available in the Legacy_System
2. THE API SHALL maintain the same business rules for redemptions as the Legacy_System
3. THE API SHALL maintain the same account lockout policy as the Legacy_System
4. THE API SHALL use the same password hashing algorithm (BCrypt) as the Legacy_System
5. THE API SHALL maintain the same database schema as the Legacy_System
6. THE API SHALL support the same session timeout duration (30 minutes) as the Legacy_System
7. THE API SHALL maintain the same transaction ID format as the Legacy_System
8. THE API SHALL preserve all existing data relationships and constraints

