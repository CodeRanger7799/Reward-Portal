package com.rewardportal.facade.controller;

import com.rewardportal.api.model.LoginRequest;
import com.rewardportal.api.model.LoginResponse;
import com.rewardportal.facade.mapper.AuthApiMapper;
import com.rewardportal.management.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for authentication operations.
 * Handles user login and logout endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthenticationService authenticationService;
    private final AuthApiMapper authApiMapper;
    
    public AuthController(AuthenticationService authenticationService, AuthApiMapper authApiMapper) {
        this.authenticationService = authenticationService;
        this.authApiMapper = authApiMapper;
    }
    
    /**
     * Authenticate user with username and password.
     * Returns JWT token on successful authentication.
     * 
     * @param loginRequest the login credentials
     * @param request the HTTP servlet request for IP address extraction
     * @return LoginResponse with JWT token and user information
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {
        
        log.info("Login attempt for username: {}", loginRequest.getUsername());
        
        String ipAddress = getClientIpAddress(request);
        
        try {
            // Authenticate user and generate JWT token
            AuthenticationService.LoginResponse serviceResponse = 
                authenticationService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
            
            // Record successful login attempt
            authenticationService.recordLoginAttempt(loginRequest.getUsername(), true, ipAddress);
            
            // Convert service response to API model
            LoginResponse apiResponse = authApiMapper.toApiModel(
                null, // UserDTO not needed, service response has all info
                serviceResponse.getToken(),
                serviceResponse.getExpiresIn()
            );
            
            // Set userId and username from service response
            apiResponse.setUserId(serviceResponse.getUserId());
            apiResponse.setUsername(serviceResponse.getUsername());
            
            log.info("Login successful for username: {}", loginRequest.getUsername());
            
            return ResponseEntity.ok(apiResponse);
            
        } catch (Exception ex) {
            // Record failed login attempt
            authenticationService.recordLoginAttempt(loginRequest.getUsername(), false, ipAddress);
            log.warn("Login failed for username: {}", loginRequest.getUsername());
            throw ex;
        }
    }
    
    /**
     * Logout endpoint.
     * Since JWT is stateless, this is primarily for client-side token removal.
     * 
     * @return success message
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        log.info("Logout request received");
        return ResponseEntity.ok(Map.of("message", "Logout successful"));
    }
    
    /**
     * Extract client IP address from HTTP request.
     * Checks X-Forwarded-For header for proxy scenarios.
     * 
     * @param request the HTTP servlet request
     * @return the client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
