# Reward Portal - Spring Boot REST API

<div align="center">

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)

![Hibernate](https://img.shields.io/badge/Hibernate-6.x-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Auth-000000?style=for-the-badge&logo=json-web-tokens&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![JUnit5](https://img.shields.io/badge/JUnit5-Testing-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Postman](https://img.shields.io/badge/Postman-Collection-FF6C37?style=for-the-badge&logo=postman&logoColor=white)

</div>

---

## Overview

A modern, enterprise-grade reward redemption portal built with Spring Boot 3.x, featuring JWT authentication, role-based access control, and comprehensive REST APIs.

This application allows users to browse reward items, redeem items using points, and view their transaction history. It includes bank system integration for points management and comprehensive security features.

## Architecture

The application follows a clean, layered architecture with clear separation of concerns:

```
reward-portal-parent/
├── reward-portal-api/          # OpenAPI specification
├── reward-portal-facade/        # REST API layer (Controllers, Security, Mappers)
├── reward-portal-management/    # Business logic layer (Services, DTOs)
└── reward-portal-db-adapter/    # Data access layer (Entities, Repositories)
```

### Key Design Patterns

- **Hexagonal Architecture**: Clear separation between API, business logic, and data layers
- **DTO Pattern**: Separate models for API, business, and persistence layers
- **MapStruct**: Type-safe object mapping between layers
- **Repository Pattern**: Spring Data JPA repositories for data access
- **Service Layer**: Business logic encapsulation with transactional boundaries

## 🛠️ Technology Stack

<table>
<tr>
<td align="center" width="96">
<img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/java/java-original.svg" width="48" height="48" alt="Java" />
<br>Java 17
</td>
<td align="center" width="96">
<img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/spring/spring-original.svg" width="48" height="48" alt="Spring Boot" />
<br>Spring Boot
</td>
<td align="center" width="96">
<img src="https://www.vectorlogo.zone/logos/springio/springio-icon.svg" width="48" height="48" alt="Spring Security" />
<br>Spring Security
</td>
<td align="center" width="96">
<img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/postgresql/postgresql-original.svg" width="48" height="48" alt="PostgreSQL" />
<br>PostgreSQL
</td>
<td align="center" width="96">
<img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/maven/maven-original.svg" width="48" height="48" alt="Maven" />
<br>Maven
</td>
</tr>
<tr>
<td align="center" width="96">
<img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/docker/docker-original.svg" width="48" height="48" alt="Docker" />
<br>Docker
</td>
<td align="center" width="96">
<img src="https://www.vectorlogo.zone/logos/hibernate/hibernate-icon.svg" width="48" height="48" alt="Hibernate" />
<br>Hibernate
</td>
<td align="center" width="96">
<img src="https://jwt.io/img/pic_logo.svg" width="48" height="48" alt="JWT" />
<br>JWT
</td>
<td align="center" width="96">
<img src="https://static1.smartbear.co/swagger/media/assets/images/swagger_logo.svg" width="48" height="48" alt="Swagger" />
<br>Swagger
</td>
<td align="center" width="96">
<img src="https://www.vectorlogo.zone/logos/getpostman/getpostman-icon.svg" width="48" height="48" alt="Postman" />
<br>Postman
</td>
</tr>
</table>

### Core Technologies

- **Framework**: Spring Boot 3.2.1
- **Security**: Spring Security 6.x with JWT authentication
- **ORM**: Spring Data JPA with Hibernate 6.x
- **Database**: PostgreSQL 15 (production), H2 (testing)
- **Object Mapping**: MapStruct 1.5.5
- **API Documentation**: SpringDoc OpenAPI 2.3.0
- **Testing**: JUnit 5, Mockito, jqwik (property-based testing)
- **Build Tool**: Maven 3.9+
- **Java Version**: 17

## 📋 Prerequisites

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?style=flat-square&logo=apache-maven&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-12+-316192?style=flat-square&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Optional-2496ED?style=flat-square&logo=docker&logoColor=white)

- Java 17 or higher
- Maven 3.9+
- PostgreSQL 12+ (for production/development)
- Docker (optional, for containerized PostgreSQL)

## 🚀 Quick Start

### 1. Database Setup

#### Option A: Using Docker (Recommended)

```bash
docker run --name reward-portal-db \
  -e POSTGRES_DB=reward_portal \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=password \
  -p 5432:5432 \
  -d postgres:15
```

#### Option B: Local PostgreSQL Installation

```bash
# macOS
brew install postgresql@15
brew services start postgresql@15

# Linux (Ubuntu/Debian)
sudo apt-get install postgresql postgresql-contrib
sudo systemctl start postgresql

# Create database
psql -U postgres -c "CREATE DATABASE reward_portal;"
```

### 2. Initialize Database Schema

```bash
psql -U postgres -d reward_portal -f src/main/resources/db/schema.sql
```

### 3. Load Sample Data (Optional)

```bash
# Create sample data script if needed
psql -U postgres -d reward_portal << EOF
-- Insert sample bank system
INSERT INTO bank_systems (name, api_key, active) 
VALUES ('Test Bank', 'test-api-key-12345', true);

-- Insert sample user
INSERT INTO users (username, password_hash, bank_system_id, reward_points, account_locked)
VALUES ('john.doe', '\$2a\$10\$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, 10000.00, false);

-- Insert sample categories
INSERT INTO categories (name, description, display_order)
VALUES 
  ('Electronics', 'Electronic devices and gadgets', 1),
  ('Home & Garden', 'Home improvement and garden items', 2),
  ('Travel', 'Travel vouchers and experiences', 3);

-- Insert sample items
INSERT INTO items (category_id, name, description, image_url, points_required, available)
VALUES 
  (1, 'Wireless Headphones', 'Premium noise-cancelling headphones', 'https://example.com/headphones.jpg', 5000.00, true),
  (1, 'Smart Watch', 'Fitness tracking smart watch', 'https://example.com/watch.jpg', 3000.00, true),
  (2, 'Coffee Maker', 'Programmable coffee maker', 'https://example.com/coffee.jpg', 2000.00, true);
EOF
```

### 4. Configure Environment Variables

Create a `.env` file or export environment variables:

```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/reward_portal
export DB_USERNAME=postgres
export DB_PASSWORD=password
export JWT_SECRET=your-secret-key-must-be-at-least-32-characters-long-for-hs256
```

### 5. Build and Run

```bash
# Build all modules
mvn clean install

# Run the application
cd reward-portal-parent/reward-portal-facade
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application will start on `http://localhost:8080`

## 📚 API Documentation

Once the application is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html 📖
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs 📄
- **Health Check**: http://localhost:8080/actuator/health ❤️

## 🧪 Testing the API

### Using Postman

![Postman](https://img.shields.io/badge/Postman-Collection%20Included-FF6C37?style=flat-square&logo=postman&logoColor=white)

1. Import the Postman collection: `postman-collection.json`
2. The collection includes all endpoints with sample data
3. Start with the "Login" request to get a JWT token
4. The token is automatically saved and used for subsequent requests

### Using cURL

#### 1. Login and Get JWT Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "password": "password123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "john.doe",
  "expiresIn": 1800
}
```

#### 2. Get User Info

```bash
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 3. Browse Categories

```bash
curl -X GET http://localhost:8080/api/categories \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 4. Get Items by Category

```bash
curl -X GET http://localhost:8080/api/categories/1/items \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 5. Redeem an Item

```bash
curl -X POST http://localhost:8080/api/redemptions \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "itemId": 1
  }'
```

#### 6. Get Redemption History

```bash
curl -X GET "http://localhost:8080/api/users/me/redemptions?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 7. Bank Integration - Update Points (Requires API Key)

```bash
curl -X POST http://localhost:8080/api/bank/points \
  -H "Authorization: ApiKey test-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "points": 1000.0,
    "bankSystemId": 1
  }'
```

## 🧪 Running Tests

### Run All Tests

```bash
mvn test
```

### Run Specific Test Suites

```bash
# Unit tests only
mvn test -Dtest="*Test"

# Integration tests only
mvn test -Dtest="*IntegrationTest"

# Property-based tests only
mvn test -Dtest="*PropertyTest"
```

### Test Coverage

The project includes comprehensive test coverage:

- **Unit Tests**: 100+ tests covering services, mappers, security components
- **Integration Tests**: 126 tests covering end-to-end flows
- **Property-Based Tests**: Formal correctness validation using jqwik

## ⚙️ Configuration Profiles

### Development Profile (`dev`)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Features:
- Verbose logging (DEBUG level)
- SQL query logging enabled
- Permissive CORS for local development
- Detailed error messages
- All actuator endpoints exposed

### Production Profile (`prod`)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Features:
- Minimal logging (WARN level)
- SQL query logging disabled
- Restrictive CORS
- Minimal error details
- Limited actuator endpoints

### Test Profile (`test`)

Automatically activated during test execution:
- H2 in-memory database
- Fast startup
- Isolated test data

## 🔒 Security

### Authentication

The application uses JWT (JSON Web Token) for user authentication:

1. User logs in with username/password
2. Server validates credentials and returns JWT token
3. Client includes token in `Authorization: Bearer <token>` header
4. Token expires after 30 minutes

### Authorization

Two authentication mechanisms:

1. **JWT Authentication**: For user endpoints
   - Header: `Authorization: Bearer <jwt-token>`
   - Used for: /api/users/*, /api/categories/*, /api/items/*, /api/redemptions/*

2. **API Key Authentication**: For bank integration endpoints
   - Header: `Authorization: ApiKey <api-key>`
   - Used for: /api/bank/*
   - Requires ROLE_BANK_SYSTEM role

### Account Lockout

Protection against brute force attacks:
- Account locks after 5 failed login attempts
- Lockout duration: 15 minutes
- Automatic unlock after lockout period

## 🌐 API Endpoints

### Authentication
- `POST /api/auth/login` - Login and get JWT token
- `POST /api/auth/logout` - Logout (client-side token removal)

### Catalog
- `GET /api/categories` - Get all categories
- `GET /api/categories/{categoryId}/items` - Get items by category
- `GET /api/items/{itemId}` - Get item details

### Redemptions
- `POST /api/redemptions` - Redeem an item

### User Dashboard
- `GET /api/users/me` - Get current user info
- `GET /api/users/me/redemptions` - Get redemption history (paginated)

### Bank Integration
- `POST /api/bank/points` - Update user points (requires API key)

### Health & Documentation
- `GET /actuator/health` - Health check
- `GET /v3/api-docs` - OpenAPI specification
- `GET /swagger-ui/index.html` - Swagger UI

## 🔧 Environment Variables

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `DATABASE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/reward_portal` | Yes |
| `DB_USERNAME` | Database username | `postgres` | Yes |
| `DB_PASSWORD` | Database password | `password` | Yes |
| `JWT_SECRET` | JWT signing secret (min 32 chars) | - | Yes |
| `CORS_ALLOWED_ORIGINS` | Allowed CORS origins | `http://localhost:3000` | No |

## 📁 Project Structure

```
reward-portal-parent/
├── reward-portal-api/                    # OpenAPI specification module
│   └── src/main/resources/
│       └── openapi.yaml                  # API contract definition
│
├── reward-portal-facade/                 # REST API layer
│   └── src/main/java/com/rewardportal/facade/
│       ├── controller/                   # REST controllers
│       ├── security/                     # Security filters and components
│       ├── config/                       # Spring configuration
│       ├── mapper/                       # API ↔ DTO mappers
│       └── exception/                    # Exception handlers
│
├── reward-portal-management/             # Business logic layer
│   └── src/main/java/com/rewardportal/management/
│       ├── service/                      # Service interfaces
│       ├── impl/                         # Service implementations
│       ├── mapper/                       # DTO ↔ Entity mappers
│       └── security/                     # JWT token provider
│
└── reward-portal-db-adapter/             # Data access layer
    └── src/main/java/com/rewardportal/db/
        ├── entity/                       # JPA entities
        └── repository/                   # Spring Data repositories
```

## 🗄️ Database Schema

### Tables

- `bank_systems` - Bank system configurations and API keys
- `users` - User accounts with credentials and points
- `categories` - Reward item categories
- `items` - Reward items available for redemption
- `redemptions` - Redemption transaction records
- `login_attempts` - Failed login attempt tracking

### Key Relationships

- Users belong to a bank system (many-to-one)
- Items belong to a category (many-to-one)
- Redemptions link users and items (many-to-one for both)

## 💻 Development

### Code Generation

MapStruct mappers are generated during compilation:

```bash
mvn clean compile
```

Generated mappers are in `target/generated-sources/annotations/`

### Adding New Endpoints

1. Define endpoint in `openapi.yaml`
2. Create controller in `reward-portal-facade`
3. Create service interface in `reward-portal-management`
4. Implement service in `reward-portal-management/impl`
5. Add repository methods if needed in `reward-portal-db-adapter`
6. Create mappers for data transformation
7. Write unit and integration tests

### Running in IDE

Import as Maven project in your IDE:

- **IntelliJ IDEA**: File → Open → Select root `pom.xml`
- **Eclipse**: File → Import → Maven → Existing Maven Projects
- **VS Code**: Open folder with Java extension pack installed

Run `RewardPortalApplication.java` with active profile `dev`

## 🐛 Troubleshooting

### Database Connection Issues

```bash
# Check PostgreSQL is running
pg_isready -h localhost -p 5432

# Test connection
psql -U postgres -d reward_portal -c "SELECT 1;"
```

### Port Already in Use

Change the port in `application-dev.yml`:

```yaml
server:
  port: 8081
```

### Build Failures

```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```

### JWT Token Issues

- Ensure JWT_SECRET is at least 32 characters
- Check token expiration (default: 30 minutes)
- Verify token format: `Bearer <token>`

### API Key Authentication Issues

- Verify API key format: `ApiKey <key>`
- Check bank system is active in database
- Ensure API key matches database record

## ⚡ Performance Considerations

- **Connection Pooling**: HikariCP with optimized settings
- **JPA Optimization**: Lazy loading, query optimization
- **Caching**: Consider adding Spring Cache for categories/items
- **Database Indexing**: Indexes on foreign keys and frequently queried columns

## 🔐 Security Best Practices

- JWT secrets stored in environment variables
- Passwords hashed with BCrypt (strength 10)
- Account lockout protection against brute force
- CORS configured per environment
- SQL injection prevention via JPA/Hibernate
- Input validation on all endpoints

## 📊 Monitoring

### Health Checks

```bash
curl http://localhost:8080/actuator/health
```

### Metrics (Development)

```bash
curl http://localhost:8080/actuator/metrics
```

## 🚀 Deployment

### Building for Production

```bash
mvn clean package -Pprod
```

### Running in Production

```bash
java -jar reward-portal-parent/reward-portal-facade/target/reward-portal-facade-1.0.0.jar \
  --spring.profiles.active=prod \
  --DATABASE_URL=jdbc:postgresql://prod-db:5432/reward_portal \
  --DB_USERNAME=prod_user \
  --DB_PASSWORD=secure_password \
  --JWT_SECRET=your-production-secret-key-at-least-32-characters
```

### Docker Deployment

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY reward-portal-parent/reward-portal-facade/target/reward-portal-facade-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

Build and run:

```bash
docker build -t reward-portal:latest .
docker run -p 8080:8080 \
  -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5432/reward_portal \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=password \
  -e JWT_SECRET=your-secret-key \
  reward-portal:latest
```

## 🧪 API Testing

### Postman Collection

Import `postman-collection.json` into Postman:

1. Open Postman
2. Click "Import" → Select `postman-collection.json`
3. Collection includes all endpoints with sample data
4. JWT token is automatically captured and reused

### Test Flow

1. **Login**: POST /api/auth/login → Get JWT token
2. **Get User Info**: GET /api/users/me
3. **Browse Categories**: GET /api/categories
4. **View Items**: GET /api/categories/1/items
5. **Redeem Item**: POST /api/redemptions
6. **View History**: GET /api/users/me/redemptions

## 🔄 Migration from Legacy System

This application is a modernized version of a legacy Struts 2 application. Key improvements:

### Before (Legacy) ❌
- Struts 2 with JSP views
- Apache Shiro security
- Monolithic architecture
- Server-side rendering

### After (Modern) ✅
- Spring Boot REST API
- Spring Security with JWT
- Layered hexagonal architecture
- Stateless API for SPA/mobile clients
- Comprehensive test coverage
- OpenAPI documentation
- Property-based testing for correctness

## 🤝 Contributing

### Code Style

- Follow Java naming conventions
- Use Lombok for boilerplate reduction
- Write comprehensive JavaDoc for public APIs
- Maintain test coverage above 80%

### Testing Requirements

- Unit tests for all service methods
- Integration tests for all endpoints
- Property-based tests for critical business logic

## 📄 License

[Add your license information here]

## 💬 Support

For issues or questions:
- Email: support@rewardportal.com
- Documentation: http://localhost:8080/swagger-ui/index.html

---

<div align="center">

Made with ❤️ using Spring Boot

![Build Status](https://img.shields.io/badge/build-passing-brightgreen?style=flat-square)
![Test Coverage](https://img.shields.io/badge/coverage-80%25-green?style=flat-square)
![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)

</div>

