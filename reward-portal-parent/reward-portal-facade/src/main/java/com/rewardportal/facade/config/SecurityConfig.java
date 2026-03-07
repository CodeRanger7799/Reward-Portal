package com.rewardportal.facade.config;

import com.rewardportal.facade.security.BankApiKeyAuthenticationFilter;
import com.rewardportal.facade.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Spring Security configuration for the Reward Portal API.
 * Configures JWT-based authentication, bank API key authentication, and authorization rules.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final BankApiKeyAuthenticationFilter bankApiKeyAuthenticationFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            BankApiKeyAuthenticationFilter bankApiKeyAuthenticationFilter,
            CorsConfigurationSource corsConfigurationSource
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.bankApiKeyAuthenticationFilter = bankApiKeyAuthenticationFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    /**
     * Configure the security filter chain with authentication and authorization rules.
     * 
     * Filter chain order:
     * 1. BankApiKeyAuthenticationFilter - validates API keys for /api/bank/** endpoints
     * 2. JwtAuthenticationFilter - validates JWT tokens for other protected endpoints
     * 3. UsernamePasswordAuthenticationFilter - Spring Security default
     * 
     * @param http HttpSecurity configuration
     * @return configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for stateless REST API
            .csrf(csrf -> csrf.disable())
            
            // Enable CORS with custom configuration from CorsConfig
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            
            // Configure stateless session management (no server-side sessions)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers("/api/auth/login").permitAll()
                
                // Bank endpoints - require ROLE_BANK_SYSTEM
                .requestMatchers("/api/bank/**").hasRole("BANK_SYSTEM")
                
                // All other API endpoints - require authentication
                .requestMatchers("/api/**").authenticated()
                
                // Documentation endpoints - public access
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                
                // Actuator endpoints - public access
                .requestMatchers("/actuator/**").permitAll()
                
                // All other requests - require authentication
                .anyRequest().authenticated()
            )
            
            // Add custom authentication filters
            // JwtAuthenticationFilter runs before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            
            // BankApiKeyAuthenticationFilter runs before JwtAuthenticationFilter
            .addFilterBefore(bankApiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt password encoder bean for password hashing and validation.
     * Uses BCrypt algorithm for secure password storage.
     * 
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }
}
