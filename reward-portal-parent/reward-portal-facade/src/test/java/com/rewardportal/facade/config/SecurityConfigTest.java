package com.rewardportal.facade.config;

import com.rewardportal.facade.security.BankApiKeyAuthenticationFilter;
import com.rewardportal.facade.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for SecurityConfig.
 */
@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Mock
    private BankApiKeyAuthenticationFilter bankApiKeyAuthenticationFilter;

    @Mock
    private CorsConfigurationSource corsConfigurationSource;

    @Test
    void securityConfig_shouldBeInstantiable() {
        // Arrange & Act
        SecurityConfig securityConfig = new SecurityConfig(
                jwtAuthenticationFilter,
                bankApiKeyAuthenticationFilter,
                corsConfigurationSource
        );

        // Assert
        assertThat(securityConfig).isNotNull();
    }
}
