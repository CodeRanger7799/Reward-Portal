package com.rewardportal.facade.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for CORS (Cross-Origin Resource Sharing).
 * Allows externalization of CORS settings for different environments.
 */
@Component
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {

    /**
     * List of allowed origins (e.g., http://localhost:3000, http://localhost:5173)
     */
    private List<String> allowedOrigins;

    /**
     * List of allowed HTTP methods (e.g., GET, POST, PUT, DELETE, OPTIONS)
     */
    private List<String> allowedMethods;

    /**
     * List of allowed headers (e.g., Content-Type, Authorization)
     */
    private List<String> allowedHeaders;

    /**
     * List of exposed headers (e.g., Authorization)
     */
    private List<String> exposedHeaders;

    /**
     * Whether credentials (cookies, authorization headers) are allowed
     */
    private boolean allowCredentials = true;

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public List<String> getAllowedMethods() {
        return allowedMethods;
    }

    public void setAllowedMethods(List<String> allowedMethods) {
        this.allowedMethods = allowedMethods;
    }

    public List<String> getAllowedHeaders() {
        return allowedHeaders;
    }

    public void setAllowedHeaders(List<String> allowedHeaders) {
        this.allowedHeaders = allowedHeaders;
    }

    public List<String> getExposedHeaders() {
        return exposedHeaders;
    }

    public void setExposedHeaders(List<String> exposedHeaders) {
        this.exposedHeaders = exposedHeaders;
    }

    public boolean isAllowCredentials() {
        return allowCredentials;
    }

    public void setAllowCredentials(boolean allowCredentials) {
        this.allowCredentials = allowCredentials;
    }
}
