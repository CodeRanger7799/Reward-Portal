package com.rewardportal.facade.security;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.management.service.BankIntegrationService;
import com.rewardportal.management.service.ResourceNotFoundException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BankApiKeyAuthenticationFilter.
 */
@ExtendWith(MockitoExtension.class)
class BankApiKeyAuthenticationFilterTest {

    @Mock
    private BankIntegrationService bankIntegrationService;

    @Mock
    private FilterChain filterChain;

    private BankApiKeyAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new BankApiKeyAuthenticationFilter(bankIntegrationService);
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_WithValidApiKeyOnBankEndpoint_SetsAuthentication() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/bank/points");
        request.addHeader("Authorization", "ApiKey valid-api-key-123");

        MockHttpServletResponse response = new MockHttpServletResponse();

        BankSystemEntity bankSystem = new BankSystemEntity();
        bankSystem.setId(1L);
        bankSystem.setName("Test Bank");
        bankSystem.setActive(true);

        when(bankIntegrationService.validateApiKey("valid-api-key-123")).thenReturn(bankSystem);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isEqualTo("Test Bank");
        assertThat(authentication.getAuthorities())
                .hasSize(1)
                .extracting("authority")
                .containsExactly("ROLE_BANK_SYSTEM");

        verify(bankIntegrationService).validateApiKey("valid-api-key-123");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_WithInvalidApiKeyOnBankEndpoint_DoesNotSetAuthentication() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/bank/points");
        request.addHeader("Authorization", "ApiKey invalid-api-key");

        MockHttpServletResponse response = new MockHttpServletResponse();

        when(bankIntegrationService.validateApiKey("invalid-api-key"))
                .thenThrow(new ResourceNotFoundException("Invalid API key"));

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNull();

        verify(bankIntegrationService).validateApiKey("invalid-api-key");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_WithMissingAuthorizationHeaderOnBankEndpoint_DoesNotSetAuthentication() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/bank/points");

        MockHttpServletResponse response = new MockHttpServletResponse();

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNull();

        verify(bankIntegrationService, never()).validateApiKey(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_WithWrongAuthorizationSchemeOnBankEndpoint_DoesNotSetAuthentication() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/bank/points");
        request.addHeader("Authorization", "Bearer jwt-token-123");

        MockHttpServletResponse response = new MockHttpServletResponse();

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNull();

        verify(bankIntegrationService, never()).validateApiKey(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_OnNonBankEndpoint_SkipsFilterLogic() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/users/me");
        request.addHeader("Authorization", "ApiKey valid-api-key-123");

        MockHttpServletResponse response = new MockHttpServletResponse();

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNull();

        verify(bankIntegrationService, never()).validateApiKey(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_WithValidApiKeyOnBankSubEndpoint_SetsAuthentication() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/bank/points/update");
        request.addHeader("Authorization", "ApiKey valid-api-key-456");

        MockHttpServletResponse response = new MockHttpServletResponse();

        BankSystemEntity bankSystem = new BankSystemEntity();
        bankSystem.setId(2L);
        bankSystem.setName("Another Bank");
        bankSystem.setActive(true);

        when(bankIntegrationService.validateApiKey("valid-api-key-456")).thenReturn(bankSystem);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isEqualTo("Another Bank");
        assertThat(authentication.getAuthorities())
                .hasSize(1)
                .extracting("authority")
                .containsExactly("ROLE_BANK_SYSTEM");

        verify(bankIntegrationService).validateApiKey("valid-api-key-456");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_WithEmptyApiKey_DoesNotSetAuthentication() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/bank/points");
        request.addHeader("Authorization", "ApiKey ");

        MockHttpServletResponse response = new MockHttpServletResponse();

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNull();

        verify(bankIntegrationService, never()).validateApiKey(anyString());
        verify(filterChain).doFilter(request, response);
    }
}
