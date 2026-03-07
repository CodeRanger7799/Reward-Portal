package com.rewardportal.facade.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for CORS configuration.
 * Verifies that CORS headers are correctly set for allowed origins and preflight requests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Test that CORS headers are present for allowed origin (localhost:3000).
     * Validates Requirements 11.1, 11.2, 11.3, 11.4, 11.5
     */
    @Test
    void corsHeaders_forAllowedOrigin_shouldBePresent() throws Exception {
        mockMvc.perform(get("/api/auth/login")
                .header("Origin", "http://localhost:3000"))
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    /**
     * Test that CORS headers are present for allowed origin (localhost:5173).
     * Validates Requirements 11.1, 11.2
     */
    @Test
    void corsHeaders_forViteDevServer_shouldBePresent() throws Exception {
        mockMvc.perform(get("/api/auth/login")
                .header("Origin", "http://localhost:5173"))
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    /**
     * Test that preflight OPTIONS requests are handled correctly.
     * Validates Requirements 11.3, 11.4, 11.5, 11.6
     */
    @Test
    void preflightRequest_shouldReturnCorsHeaders() throws Exception {
        mockMvc.perform(options("/api/categories")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "Authorization"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
            .andExpect(header().exists("Access-Control-Allow-Methods"))
            .andExpect(header().exists("Access-Control-Allow-Headers"))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    /**
     * Test that allowed methods are correctly configured.
     * Validates Requirement 11.3
     */
    @Test
    void preflightRequest_shouldIncludeAllowedMethods() throws Exception {
        mockMvc.perform(options("/api/redemptions")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Methods", 
                org.hamcrest.Matchers.containsString("GET")))
            .andExpect(header().string("Access-Control-Allow-Methods", 
                org.hamcrest.Matchers.containsString("POST")))
            .andExpect(header().string("Access-Control-Allow-Methods", 
                org.hamcrest.Matchers.containsString("PUT")))
            .andExpect(header().string("Access-Control-Allow-Methods", 
                org.hamcrest.Matchers.containsString("DELETE")))
            .andExpect(header().string("Access-Control-Allow-Methods", 
                org.hamcrest.Matchers.containsString("OPTIONS")));
    }

    /**
     * Test that allowed headers are correctly configured.
     * Validates Requirement 11.4
     */
    @Test
    void preflightRequest_shouldIncludeAllowedHeaders() throws Exception {
        mockMvc.perform(options("/api/users/me")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "Content-Type,Authorization"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Headers", 
                org.hamcrest.Matchers.containsString("Content-Type")))
            .andExpect(header().string("Access-Control-Allow-Headers", 
                org.hamcrest.Matchers.containsString("Authorization")));
    }

    /**
     * Test that exposed headers include Authorization header.
     * Validates Requirement 11.5
     */
    @Test
    void corsResponse_shouldExposeAuthorizationHeader() throws Exception {
        mockMvc.perform(get("/api/auth/login")
                .header("Origin", "http://localhost:3000"))
            .andExpect(header().string("Access-Control-Expose-Headers", 
                org.hamcrest.Matchers.containsString("Authorization")));
    }

    /**
     * Test that credentials are supported.
     * Validates that cookies and authorization headers can be sent with requests.
     */
    @Test
    void corsConfiguration_shouldSupportCredentials() throws Exception {
        mockMvc.perform(get("/api/auth/login")
                .header("Origin", "http://localhost:3000"))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }
}
