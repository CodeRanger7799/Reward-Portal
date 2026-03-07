package com.rewardportal.management.security;

import net.jqwik.api.*;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JwtTokenProvider
 */
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private static final String TEST_SECRET = "test-secret-key-must-be-at-least-32-characters-long";

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(TEST_SECRET);
    }

    @Test
    void testGenerateToken() {
        // Given
        Long userId = 1L;
        String username = "testuser";

        // When
        String token = jwtTokenProvider.generateToken(userId, username);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testValidateToken_ValidToken() {
        // Given
        Long userId = 1L;
        String username = "testuser";
        String token = jwtTokenProvider.generateToken(userId, username);

        // When
        boolean isValid = jwtTokenProvider.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testValidateToken_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testGetUserIdFromToken() {
        // Given
        Long userId = 123L;
        String username = "testuser";
        String token = jwtTokenProvider.generateToken(userId, username);

        // When
        Long extractedUserId = jwtTokenProvider.getUserIdFromToken(token);

        // Then
        assertEquals(userId, extractedUserId);
    }

    @Test
    void testGetUsernameFromToken() {
        // Given
        Long userId = 1L;
        String username = "testuser";
        String token = jwtTokenProvider.generateToken(userId, username);

        // When
        String extractedUsername = jwtTokenProvider.getUsernameFromToken(token);

        // Then
        assertEquals(username, extractedUsername);
    }

    @Test
    void testGetExpirationTime() {
        // When
        long expirationTime = jwtTokenProvider.getExpirationTime();

        // Then
        assertEquals(1800, expirationTime); // 30 minutes in seconds
    }

    @Test
    void testTokenContainsBothUserIdAndUsername() {
        // Given
        Long userId = 456L;
        String username = "john.doe";
        String token = jwtTokenProvider.generateToken(userId, username);

        // When
        Long extractedUserId = jwtTokenProvider.getUserIdFromToken(token);
        String extractedUsername = jwtTokenProvider.getUsernameFromToken(token);

        // Then
        assertEquals(userId, extractedUserId);
        assertEquals(username, extractedUsername);
    }

    @Test
    void testConstructor_ThrowsExceptionForShortSecret() {
        // Given
        String shortSecret = "short";

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            new JwtTokenProvider(shortSecret);
        });
    }

    /**
     * Property 2: Valid credentials produce valid JWT tokens
     * Validates: Requirements 3.3, 3.10, 3.8
     * 
     * For any user with valid credentials, when authentication is successful,
     * the returned JWT token should contain the user ID and username in its
     * payload and have a 30-minute expiration.
     */
    @Property(tries = 100)
    void property_validCredentialsProduceValidJwtTokens(
            @ForAll @LongRange(min = 1L, max = 999999L) Long userId,
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars String username
    ) {
        // Given: A JWT token provider
        JwtTokenProvider tokenProvider = new JwtTokenProvider(TEST_SECRET);

        // When: Generate JWT token with valid user credentials
        String token = tokenProvider.generateToken(userId, username);

        // Then: Token should be valid
        assertTrue(tokenProvider.validateToken(token), 
                "Generated token should be valid");

        // Then: Token should contain correct user ID
        Long extractedUserId = tokenProvider.getUserIdFromToken(token);
        assertEquals(userId, extractedUserId, 
                "Token should contain the correct user ID");

        // Then: Token should contain correct username
        String extractedUsername = tokenProvider.getUsernameFromToken(token);
        assertEquals(username, extractedUsername, 
                "Token should contain the correct username");

        // Then: Token expiration should be 30 minutes (1800 seconds)
        long expirationTime = tokenProvider.getExpirationTime();
        assertEquals(1800L, expirationTime, 
                "Token expiration should be 30 minutes (1800 seconds)");
    }
}
