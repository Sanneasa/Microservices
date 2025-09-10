package com.example.trainee_assignment.services.impl;
import com.example.trainee_assignment.entRepo.StoredToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisTokenService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final String TOKEN_PREFIX = "valid_token:";

    // Store a valid token in Redis
    public void storedToken(String token, String userId, boolean isAccessToken, Instant expiration) {
        try {
            StoredToken storedToken = StoredToken.builder()
                    .token(token)
                    .userId(userId)
                    .isAccessToken(isAccessToken)
                    .expiration(expiration)
                    .build();

            String key = TOKEN_PREFIX + token;
            Duration ttl = Duration.between(Instant.now(), expiration);

            if (!ttl.isNegative() && !ttl.isZero()) {
                redisTemplate.opsForValue().set(key, storedToken, ttl);

                // ENHANCED LOGGING for debugging
                String tokenType = isAccessToken ? "ACCESS" : "REFRESH";
                log.info("{} TOKEN STORED: User={}, TTL={}s, Key={}",
                        tokenType, userId, ttl.getSeconds(), key.substring(0, Math.min(30, key.length())) + "...");

                // Verify it was actually stored
                Object verification = redisTemplate.opsForValue().get(key);
                if (verification != null) {
                    log.info("Token storage VERIFIED in Redis");
                } else {
                    log.error("Token storage FAILED - not found after storing!");
                }
            } else {
                log.warn("Token already expired, NOT storing in Redis. User: {}, TTL: {}s", userId, ttl.getSeconds());
            }
        } catch (Exception e) {
            log.error("CRITICAL ERROR storing token in Redis: ", e);
            throw new RuntimeException("Failed to store token in Redis", e);
        }
    }

    // Check if token exists and is valid in Redis
    public boolean isTokenValid(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Cannot validate null or empty token");
            return false;
        }
        String key = TOKEN_PREFIX + token;
        try {
            log.debug("🔍 Checking token validity in Redis: {}", key.substring(0, Math.min(30, key.length())) + "...");

            Object storedTokenObj = redisTemplate.opsForValue().get(key);

            if (storedTokenObj == null) {
                log.info("Token NOT FOUND in Redis: {}", key.substring(0, Math.min(30, key.length())) + "...");

                // List all keys for debugging
                Set<String> allKeys = redisTemplate.keys(TOKEN_PREFIX + "*");
                log.info("Total tokens in Redis: {}", allKeys != null ? allKeys.size() : 0);
                if (allKeys != null && allKeys.size() < 5) { // Only log if few tokens
                    allKeys.forEach(k -> log.info("Existing key: {}", k.substring(0, Math.min(40, k.length())) + "..."));
                }
                return false;
            }

            // Additional check if it's a StoredToken object
            if (storedTokenObj instanceof StoredToken) {
                StoredToken storedToken = (StoredToken) storedTokenObj;
                if (storedToken.getExpiration().isBefore(Instant.now())) {
                    log.warn("oken EXPIRED: expires={}, now={}", storedToken.getExpiration(), Instant.now());
                    redisTemplate.delete(key);
                    return false;
                }
                log.info("Token VALID in Redis: User={}, expires in {}s",
                        storedToken.getUserId(),
                        Duration.between(Instant.now(), storedToken.getExpiration()).getSeconds());
            } else {
                log.info("Token EXISTS in Redis (simple object)");
            }

            return true;

        } catch (Exception e) {
            log.error("ERROR checking token validity in Redis: ", e);
            return false;
        }
    }

    // REMOVE THIS CONFUSING METHOD or rename it clearly
    @Deprecated
    public boolean isTokenInvalid(String token) {
        log.warn("Using deprecated isTokenInvalid method - use isTokenValid instead");
        return isTokenValid(token); // This returns TRUE when token IS valid (confusing name!)
    }

    // Delete Token from Redis
    public void deleteToken(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Cannot delete null or empty token");
            return;
        }

        String key = TOKEN_PREFIX + token;

        try {
            Boolean deleted = redisTemplate.delete(key);
            String tokenPreview = token.length() > 10 ? token.substring(0, 10) + "..." : token;

            if (Boolean.TRUE.equals(deleted)) {
                log.info("Token successfully DELETED from Redis: {}", tokenPreview);
            } else {
                log.warn("Token was NOT FOUND in Redis (may have already expired): {}", tokenPreview);
            }

        } catch (Exception e) {
            log.error("Error deleting token from Redis: ", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to delete token from Redis");
        }
    }


    // Refresh token - delete old and store new
    public void refreshToken(String oldToken, String newToken, String userId, boolean isAccessToken, Instant expiration) {
        log.info("Refreshing token for user: {}", userId);
        deleteToken(oldToken);
        storedToken(newToken, userId, isAccessToken, expiration);
    }


}