# Reward Redemption Portal

A Java web application for managing reward points and item redemptions. Built with Struts 2, Spring Framework, Hibernate, and Apache Shiro for security.

## Screenshots

### Login Page
![Login Page](screenshots/login.png)
*Secure authentication with account lockout protection*

### Dashboard
![Dashboard](screenshots/dashboard.png)
*Overview of available points and recent activity*

### Catalog
![Catalog](screenshots/catalog.png)
*Browse reward items by category*

### Item Details
![Item Details](screenshots/item-detail.png)
*Detailed information about reward items*

### Redemption Confirmation
![Redemption Confirmation](screenshots/redemption-confirm.png)
*Confirm your reward redemption*

### Transaction History
![Transaction History](screenshots/history.png)
*View past redemptions and transactions*

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- PostgreSQL 12+
- Apache Tomcat 9.x (or use embedded Tomcat via Maven)

## Technology Stack

- **Web Framework**: Apache Struts 2.5.20
- **Dependency Injection**: Spring Framework 5.1.4
- **ORM**: Hibernate 5.4.0
- **Security**: Apache Shiro 1.4.1
- **Database**: PostgreSQL 42.2.5
- **Password Hashing**: BCrypt
- **REST API**: Jersey (JAX-RS) 2.27
- **Logging**: SLF4J + Logback

## Database Setup

### 1. Install PostgreSQL

If you don't have PostgreSQL installed:

```bash
# macOS
brew install postgresql@12
brew services start postgresql@12

# Linux (Ubuntu/Debian)
sudo apt-get install postgresql postgresql-contrib
sudo systemctl start postgresql
```

### 2. Create Database

```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE reward_portal;

# Exit psql
\q
```

### 3. Initialize Schema

```bash
psql -U postgres -d reward_portal -f src/main/resources/db/schema.sql
```

### 4. Load Sample Data (Optional)

```bash
psql -U postgres -d reward_portal -f src/main/resources/db/seed.sql
```

### 5. Configure Database Connection

Edit `src/main/resources/db.properties` with your database credentials:

```properties
db.driver=org.postgresql.Driver
db.url=jdbc:postgresql://localhost:5432/reward_portal
db.username=postgres
db.password=your_password
```

## Building the Application

### Compile and Package

```bash
mvn clean package
```

This creates a WAR file at `target/reward-redemption-portal.war`

## Running the Application

### Option 1: Using Embedded Tomcat (Recommended for Development)

```bash
mvn cargo:run
```

The application will be available at: `http://localhost:8080/reward-redemption-portal`

### Option 2: Deploy to External Tomcat

1. Build the WAR file:
   ```bash
   mvn clean package
   ```

2. Copy the WAR to Tomcat's webapps directory:
   ```bash
   cp target/reward-redemption-portal.war $TOMCAT_HOME/webapps/
   ```

3. Start Tomcat:
   ```bash
   $TOMCAT_HOME/bin/catalina.sh run
   ```

4. Access the application at: `http://localhost:8080/reward-redemption-portal`

## Application Features

- **User Authentication**: Secure login with Apache Shiro
- **Account Lockout**: Protection against brute force attacks
- **Catalog Browsing**: Browse reward items by category
- **Item Details**: View detailed information about reward items
- **Point Redemption**: Redeem reward points for items
- **Transaction History**: View past redemptions
- **Dashboard**: Overview of available points and recent activity

## Default Credentials

After running the seed script, you can log in with:

```
Username: [check seed.sql for default users]
Password: [check seed.sql for default passwords]
```

## Project Structure

```
src/main/java/com/rewardportal/
├── action/          # Struts 2 action classes
├── dao/             # Data access layer
├── model/           # Domain models
├── security/        # Shiro security configuration
└── service/         # Business logic layer

src/main/resources/
├── db/              # Database scripts
├── applicationContext.xml
├── hibernate.cfg.xml
├── struts.xml
└── db.properties

src/main/webapp/
├── WEB-INF/views/   # JSP views
└── css/             # Stylesheets
```

## Development

### Running Tests

```bash
mvn test
```

### Clean Build

```bash
mvn clean install
```

### View Logs

Logs are configured via `src/main/resources/logback.xml`. By default, logs are written to the console.

## Troubleshooting

### Database Connection Issues

- Verify PostgreSQL is running: `pg_isready`
- Check credentials in `db.properties`
- Ensure database exists: `psql -U postgres -l`

### Port Already in Use

If port 8080 is already in use, modify the port in `pom.xml`:

```xml
<cargo.servlet.port>8081</cargo.servlet.port>
```

### Build Failures

- Ensure Java 11 is being used: `java -version`
- Clear Maven cache: `mvn clean`
- Update dependencies: `mvn clean install -U`

## License

[Add your license information here]

## Contributors

[Add contributor information here]
