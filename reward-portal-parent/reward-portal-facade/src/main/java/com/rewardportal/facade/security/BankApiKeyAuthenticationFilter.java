package com.rewardportal.facade.security;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.management.service.BankIntegrationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Bank API key authentication filter that extracts and validates API keys from the Authorization header.
 * Only applies to /api/bank/** endpoints.
 * On successful validation, sets the authentication in the SecurityContext with ROLE_BANK_SYSTEM.
 */
@Component
public class BankApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(BankApiKeyAuthenticationFilter.class);
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String API_KEY_PREFIX = "ApiKey ";
    private static final String BANK_ENDPOINT_PATTERN = "/api/bank/**";
    private static final String ROLE_BANK_SYSTEM = "ROLE_BANK_SYSTEM";

    private final BankIntegrationService bankIntegrationService;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public BankApiKeyAuthenticationFilter(BankIntegrationService bankIntegrationService) {
        this.bankIntegrationService = bankIntegrationService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        // Only process requests to /api/bank/** endpoints
        if (!shouldApplyFilter(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String apiKey = extractApiKeyFromRequest(request);

            if (apiKey != null) {
                // Validate API key using BankIntegrationService
                BankSystemEntity bankSystem = bankIntegrationService.validateApiKey(apiKey);

                // Create authentication token with ROLE_BANK_SYSTEM authority
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                bankSystem.getName(), // Principal is the bank system name
                                null, // No credentials needed
                                Collections.singletonList(new SimpleGrantedAuthority(ROLE_BANK_SYSTEM))
                        );

                // Set additional details
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set authentication in SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);

                logger.debug("Set authentication for bank system: {} (ID: {})", 
                        bankSystem.getName(), bankSystem.getId());
            }
        } catch (Exception e) {
            logger.error("Could not set bank system authentication in security context", e);
            // Don't throw exception - let the request continue without authentication
            // Spring Security will handle 401 responses for protected endpoints
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Check if the filter should be applied to this request.
     * Only applies to /api/bank/** endpoints.
     * 
     * @param request HTTP request
     * @return true if the filter should be applied, false otherwise
     */
    private boolean shouldApplyFilter(HttpServletRequest request) {
        String requestPath = request.getRequestURI();
        return pathMatcher.match(BANK_ENDPOINT_PATTERN, requestPath);
    }

    /**
     * Extract API key from Authorization header.
     * Expected format: "Authorization: ApiKey <key>"
     * 
     * @param request HTTP request
     * @return API key or null if not present or invalid format
     */
    private String extractApiKeyFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (StringUtils.hasText(authHeader) && authHeader.startsWith(API_KEY_PREFIX)) {
            String apiKey = authHeader.substring(API_KEY_PREFIX.length());
            // Return null if the extracted API key is empty or whitespace only
            return StringUtils.hasText(apiKey) ? apiKey : null;
        }

        return null;
    }
}
