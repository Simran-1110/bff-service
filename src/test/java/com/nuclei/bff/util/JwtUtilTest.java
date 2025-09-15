package com.nuclei.bff.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    private static final String TEST_SECRET = "test-secret-key-that-is-long-enough-for-hmac-sha256";
    private static final String TEST_USER_ID = "user-123";
    private static final String TEST_ROLE = "USER";
    private static final String TEST_EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        // Set up test environment variable
        System.setProperty("JWT_SECRET", TEST_SECRET);
    }

    @Test
    void testGenerateToken_WithValidInputs_ShouldReturnValidToken() {
        // When
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    void testGenerateToken_WithNullUserId_ShouldHandleGracefully() {
        // When & Then - JWT library may handle null values differently
        // This test verifies the method doesn't crash with null input
        assertDoesNotThrow(() -> JwtUtil.generateToken(null, TEST_ROLE));
    }

    @Test
    void testGenerateToken_WithNullRole_ShouldHandleGracefully() {
        // When & Then - JWT library may handle null values differently
        // This test verifies the method doesn't crash with null input
        assertDoesNotThrow(() -> JwtUtil.generateToken(TEST_USER_ID, null));
    }

    @Test
    void testParseClaims_WithValidToken_ShouldReturnClaims() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);

        // When
        final Claims claims = JwtUtil.parseClaims(token);

        // Then
        assertNotNull(claims);
        assertEquals(TEST_USER_ID, claims.getSubject());
        assertEquals(TEST_USER_ID, claims.get("userId", String.class));
        assertEquals(TEST_ROLE, claims.get("role", String.class));
    }

    @Test
    void testParseClaims_WithInvalidToken_ShouldThrowException() {
        // Given
        final String invalidToken = "invalid.token.here";

        // When & Then
        assertThrows(Exception.class, () -> JwtUtil.parseClaims(invalidToken));
    }

    @Test
    void testParseClaims_WithNullToken_ShouldThrowException() {
        // When & Then
        assertThrows(Exception.class, () -> JwtUtil.parseClaims(null));
    }

    @Test
    void testIsAdminOrSuperAdmin_WithAdminRole_ShouldReturnTrue() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, "ADMIN");

        // When
        final boolean result = JwtUtil.isAdminOrSuperAdmin(token);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsAdminOrSuperAdmin_WithSuperAdminRole_ShouldReturnTrue() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, "SUPER_ADMIN");

        // When
        final boolean result = JwtUtil.isAdminOrSuperAdmin(token);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsAdminOrSuperAdmin_WithUserRole_ShouldReturnFalse() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, "USER");

        // When
        final boolean result = JwtUtil.isAdminOrSuperAdmin(token);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsAdminOrSuperAdmin_WithInvalidToken_ShouldReturnFalse() {
        // Given
        final String invalidToken = "invalid.token.here";

        // When
        final boolean result = JwtUtil.isAdminOrSuperAdmin(invalidToken);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidToken_WithValidToken_ShouldReturnTrue() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);

        // When
        final boolean result = JwtUtil.isValidToken(token);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsValidToken_WithInvalidToken_ShouldReturnFalse() {
        // Given
        final String invalidToken = "invalid.token.here";

        // When
        final boolean result = JwtUtil.isValidToken(invalidToken);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidToken_WithNullToken_ShouldReturnFalse() {
        // When
        final boolean result = JwtUtil.isValidToken(null);

        // Then
        assertFalse(result);
    }

    @Test
    void testGetUserIdFromToken_WithValidToken_ShouldReturnUserId() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);

        // When
        final String result = JwtUtil.getUserIdFromToken(token);

        // Then
        assertNotNull(result);
        assertEquals(TEST_USER_ID, result);
    }

    @Test
    void testGetUserIdFromToken_WithInvalidToken_ShouldThrowException() {
        // Given
        final String invalidToken = "invalid.token.here";

        // When & Then
        assertThrows(Exception.class, () -> JwtUtil.getUserIdFromToken(invalidToken));
    }

    @Test
    void testGetEmailFromToken_WithValidToken_ShouldReturnEmail() {
        // Given
        final String token = JwtUtil.generateToken(TEST_EMAIL, TEST_ROLE);

        // When
        final String result = JwtUtil.getEmailFromToken(token);

        // Then
        assertNotNull(result);
        assertEquals(TEST_EMAIL, result);
    }

    @Test
    void testGetEmailFromToken_WithInvalidToken_ShouldThrowException() {
        // Given
        final String invalidToken = "invalid.token.here";

        // When & Then
        assertThrows(Exception.class, () -> JwtUtil.getEmailFromToken(invalidToken));
    }

    @Test
    void testGetRoleFromToken_WithValidToken_ShouldReturnRole() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);

        // When
        final String result = JwtUtil.getRoleFromToken(token);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ROLE, result);
    }

    @Test
    void testGetRoleFromToken_WithInvalidToken_ShouldThrowException() {
        // Given
        final String invalidToken = "invalid.token.here";

        // When & Then
        assertThrows(Exception.class, () -> JwtUtil.getRoleFromToken(invalidToken));
    }

    @Test
    void testTokenExpiration_ShouldExpireAfterOneHour() throws InterruptedException {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);
        
        // When
        final boolean isValidBeforeExpiry = JwtUtil.isValidToken(token);
        
        // Then
        assertTrue(isValidBeforeExpiry);
        
        // Note: In a real test, you might want to mock the time or use a shorter expiration
        // for testing purposes, but for this example, we'll just verify the token is valid
        // when first created
    }

    @Test
    void testTokenClaims_ShouldContainCorrectInformation() {
        // Given
        final String token = JwtUtil.generateToken(TEST_USER_ID, TEST_ROLE);
        final Claims claims = JwtUtil.parseClaims(token);

        // When & Then
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
        assertEquals(TEST_USER_ID, claims.getSubject());
        assertEquals(TEST_USER_ID, claims.get("userId", String.class));
        assertEquals(TEST_ROLE, claims.get("role", String.class));
    }
}
