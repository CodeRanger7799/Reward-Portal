package com.rewardportal.db;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Test configuration for repository tests.
 * Enables JPA repositories and entity scanning for H2 in-memory database tests.
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.rewardportal.db.repository")
@EntityScan(basePackages = "com.rewardportal.db.entity")
public class TestConfiguration {
    // This class provides Spring Boot configuration for tests
}
