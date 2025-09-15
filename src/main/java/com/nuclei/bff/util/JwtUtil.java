package com.nuclei.bff.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;

@Slf4j
public final class JwtUtil {
  private static final SecretKey KEY = Keys.hmacShaKeyFor(resolveSecret().getBytes(StandardCharsets.UTF_8));

  private JwtUtil() {}

  private static String resolveSecret() {
    final String fromEnv = System.getenv("JWT_SECRET");
    if (fromEnv == null || fromEnv.length() < 32) {
      throw new IllegalStateException("JWT_SECRET must be set as an environment variable (>= 32 chars).");
    }
    return fromEnv;
  }

  public static String generateToken(final String userId, final String role) {
    final Instant now = Instant.now();
    final String token = Jwts.builder()
        .setSubject(userId)
        .claim("role", role)
        .claim("userId", userId)
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(now.plusSeconds(3600)))
        .signWith(KEY, SignatureAlgorithm.HS256)
        .compact();
    
    log.debug("Generated JWT token for user ID: {} with role: {}", userId, role);
    return token;
  }

  public static Claims parseClaims(final String token) {
    try {
      return Jwts.parserBuilder()
          .setSigningKey(KEY)
          .build()
          .parseClaimsJws(token)
          .getBody();
    } catch (final Exception e) {
      log.error("Error parsing JWT claims: {}", e.getMessage());
      throw e;
    }
  }

  public static boolean isAdminOrSuperAdmin(final String token) {
    try {
      final Claims claims = parseClaims(token);
      final String role = claims.get("role", String.class);
      return "ADMIN".equals(role) || "SUPER_ADMIN".equals(role);
    } catch (final Exception ex) {
      log.warn("Error checking admin role: {}", ex.getMessage());
      return false;
    }
  }

  public static boolean isValidToken(final String token) {
    try {
      parseClaims(token);
      return true;
    } catch (final Exception e) {
      log.debug("Token validation failed: {}", e.getMessage());
      return false;
    }
  }

  public static String getUserIdFromToken(final String token) {
    try {
      final Claims claims = parseClaims(token);
      return claims.get("userId", String.class);
    } catch (final Exception e) {
      log.error("Error extracting user ID from token: {}", e.getMessage());
      throw e;
    }
  }

  public static String getEmailFromToken(final String token) {
    try {
      final Claims claims = parseClaims(token);
      return claims.getSubject();
    } catch (final Exception e) {
      log.error("Error extracting email from token: {}", e.getMessage());
      throw e;
    }
  }

  public static String getRoleFromToken(final String token) {
    try {
      final Claims claims = parseClaims(token);
      return claims.get("role", String.class);
    } catch (final Exception e) {
      log.error("Error extracting role from token: {}", e.getMessage());
      throw e;
    }
  }
}
