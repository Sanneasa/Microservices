package com.example.trainee_assignment.services.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class JwtService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.access-token.expiration}")
    private long accessTokenExpiration; // in milliseconds

    @Value("${jwt.refresh-token.expiration}")
    private long refreshTokenExpiration; // in milliseconds

    public String generateToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return buildToken(extraClaims, userDetails, expiration);
    }

    /**
     * Build JWT token
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        Instant now = Instant.now();
        Instant expiryDate = now.plusMillis(expiration);

        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiryDate))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenExpired(String token) {
        try {
            Instant expiration = getExpirationFromToken(token);
            return expiration.isBefore(Instant.now());
        } catch (Exception e) {
            log.warn("Failed to check token expiration, treating as expired: {}", e.getMessage());
            return true; // Treat invalid tokens as expired
        }
    }

    /**
     * Extract expiration time from JWT token
     */
    public Instant getExpirationFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Date expiration = claims.getExpiration();
            return expiration.toInstant();
        } catch (Exception e) {
            log.error("Failed to extract expiration from token: ", e);
            throw new IllegalArgumentException("Invalid JWT token");
        }
    }

//    private Claims extractAllClaims(String token) {
//        try {
//            return Jwts
//                    .parserBuilder()
//                    .setSigningKey(getSignInKey())
//                    .build()
//                    .parseClaimsJws(token)
//                    .getBody();
//        } catch (Exception e) {
//            log.error("Failed to extract claims from token: ", e);
//            throw new IllegalArgumentException("Invalid JWT token");
//        }
//    }
    /**
     * Get signing key for JWT
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
//
//    // Inner class for detailed token validation result
//    @lombok.Builder
//    @lombok.Data
//    public static class TokenValidationResult {
//        private boolean valid;
//        private boolean expired;
//        private long remainingTimeMs;
//        private Instant expiration;
//    }
}