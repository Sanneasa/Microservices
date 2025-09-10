package com.example.trainee_assignment.services.impl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//@RequiredArgsConstructor
@Service
@Slf4j
public class TokenBlacklistService {

    @Autowired
    @Qualifier("accessTokenJwtDecoder")
    private JwtDecoder jwtDecoder;

    private final Map<String, Instant> blacklistedTokens = new ConcurrentHashMap<>();

    /**
     * Add token to blacklist with its expiration time
     */
    public void blacklistToken(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Cannot blacklist null or empty token");
            return;
        }

        try {
            // Extract expiration from JWT token using RSA decoder
            Jwt jwt = jwtDecoder.decode(token);
            Instant expiration = jwt.getExpiresAt();

            if (expiration != null) {
                blacklistedTokens.put(token, expiration);
                log.info("Token successfully blacklisted until: {}", expiration);
            } else {
                // Fallback: blacklist for a default period (e.g., 24 hours)
                Instant fallbackExpiration = Instant.now().plus(24, ChronoUnit.HOURS);
                blacklistedTokens.put(token, fallbackExpiration);
                log.warn("Token blacklisted with fallback expiration: {}", fallbackExpiration);
            }
        } catch (Exception e) {
            log.error("Failed to blacklist token: ", e);
            // Fallback: blacklist for a default period
            Instant fallbackExpiration = Instant.now().plus(24, ChronoUnit.HOURS);
            blacklistedTokens.put(token, fallbackExpiration);
            log.warn("Token blacklisted with fallback expiration due to error: {}", fallbackExpiration);
        }
    }

    /**
     * Clean up expired blacklist entries (should be called periodically)
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredEntries() {
        Instant now = Instant.now();
        int removedCount = 0;

        Iterator<Map.Entry<String, Instant>> iterator = blacklistedTokens.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Instant> entry = iterator.next();
            if (entry.getValue().isBefore(now)) {
                iterator.remove();
                removedCount++;
            }
        }

        if (removedCount > 0) {
            log.info("Cleaned up {} expired blacklist entries", removedCount);
        }
    }

}