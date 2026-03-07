package com.rewardportal.facade.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * CORS (Cross-Origin Resource Sharing) configuration for the Reward Portal API.
 * Enables frontend applications to make requests to the API from different origins.
 */
@Configuration
public class CorsConfig {

    private final CorsProperties corsProperties;

    public CorsConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    /**
     * Configure CORS settings for the application.
     * 
     * CORS allows frontend applications running on different origins (domains/ports)
     * to make requests to this API. This is essential for React/Vue/Angular frontends
     * that run on different ports during development.
     * 
     * Configuration includes:
     * - Allowed origins: Which frontend URLs can access the API
     * - Allowed methods: Which HTTP methods are permitted (GET, POST, etc.)
     * - Allowed headers: Which request headers are permitted
     * - Exposed headers: Which response headers the frontend can access
     * - Credentials: Whether cookies/auth headers are allowed
     * 
     * @return CorsConfigurationSource bean used by Spring Security
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Set allowed origins from configuration properties
        configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        
        // Set allowed HTTP methods
        configuration.setAllowedMethods(corsProperties.getAllowedMethods());
        
        // Set allowed request headers
        configuration.setAllowedHeaders(corsProperties.getAllowedHeaders());
        
        // Set exposed response headers (headers that frontend can read)
        configuration.setExposedHeaders(corsProperties.getExposedHeaders());
        
        // Enable credentials (cookies, authorization headers)
        configuration.setAllowCredentials(corsProperties.isAllowCredentials());
        
        // Register CORS configuration for all endpoints (/**)
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
