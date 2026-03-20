package com.bookstore.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility class for JWT token generation, validation, and parsing
 * Uses JJWT 0.12.x+ API (non-deprecated)
 */
@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret.key}")
    private String jwtSecret;

    @Value("${jwt.token.expiration}")
    private long jwtExpirationMs;

    private SecretKey secretKey;

    /**
     * Get or create the SecretKey for JWT signing
     * Uses explicit UTF-8 charset encoding
     *
     * @return the SecretKey for HS256
     */
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            if (jwtSecret == null || jwtSecret.length() < 32) {
                log.warn("JWT secret key is less than 32 characters");
                throw new IllegalStateException("JWT secret key must be at least 32 characters");
            }
            secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            log.debug("JWT secret key loaded with {} bytes", jwtSecret.getBytes(StandardCharsets.UTF_8).length);
        }
        return secretKey;
    }

    /**
     * Generate a JWT token from the username
     *
     * @param username the username to encode in the token
     * @return the JWT token
     */
    public String generateJwtToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * Get username from JWT token
     *
     * @param token the JWT token
     * @return the username
     */
    public String getUsernameFromJwtToken(String token) {
        Claims claims = Jwts.parser()
                .verifyingKey(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        return claims.getSubject();
    }

    /**
     * Validate JWT token
     *
     * @param token the JWT token to validate
     * @return true if token is valid, false otherwise
     */
    public boolean validateJwtToken(String token) {
        try {
            Jwts.parser()
                    .verifyingKey(getSecretKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.MalformedJwtException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
        } catch (io.jsonwebtoken.ExpiredJwtException ex) {
            log.error("Expired JWT token: {}", ex.getMessage());
        } catch (io.jsonwebtoken.UnsupportedJwtException ex) {
            log.error("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty: {}", ex.getMessage());
        } catch (Exception ex) {
            log.error("JWT validation error: {}", ex.getMessage());
        }
        return false;
    }
}
