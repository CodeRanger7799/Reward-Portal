package com.rewardportal.facade;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Main Spring Boot application class for the Reward Portal REST API.
 * 
 * This application provides RESTful endpoints for:
 * - User authentication and authorization
 * - Catalog browsing (categories and items)
 * - Item redemption with reward points
 * - User dashboard and redemption history
 * - Bank system integration for points updates
 */
@SpringBootApplication(scanBasePackages = {
    "com.rewardportal.facade",
    "com.rewardportal.management",
    "com.rewardportal.db"
})
@EnableJpaRepositories(basePackages = "com.rewardportal.db.repository")
@EntityScan(basePackages = "com.rewardportal.db.entity")
public class RewardPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(RewardPortalApplication.class, args);
    }

}
