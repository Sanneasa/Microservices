
package com.example.trainee_assignment.configs.security;

import com.example.trainee_assignment.services.impl.RedisTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final RedisTokenService redisTokenService;

    private final JwtDecoder jwtDecoder;
    public JwtAuthFilter(
            RedisTokenService redisTokenService,
            @Qualifier("accessTokenJwtDecoder") JwtDecoder jwtDecoder
    ) {
        this.redisTokenService = redisTokenService;
        this.jwtDecoder = jwtDecoder;
    }

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            // Skip filter for public endpoints
            if (isPublicEndpoint(request.getRequestURI())) {
                log.debug("Skipping JWT filter for public endpoint: {}", request.getRequestURI());
                filterChain.doFilter(request, response);
                return;
            }

            String authHeader = request.getHeader("Authorization");

            // Check if authorization header is present
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.debug("Missing or invalid Authorization header for URI: {}", request.getRequestURI());
                sendUnauthorizedError(response, "Missing or invalid authorization header");
                return;
            }

            String token = authHeader.substring(7).trim();
            if (token.isEmpty()) {
                log.warn("Empty token provided for URI: {}", request.getRequestURI());
                sendUnauthorizedError(response, "Empty token provided");
                return;
            }

            // Step 1: Check if token exists in Redis (session validation)
            if (!redisTokenService.isTokenValid(token)) {  // FIXED: Use positive method name
                String tokenPreview = token.length() > 10
                        ? token.substring(0, 10) + "..." : "null";
                log.warn("Token not found in Redis (invalid/expired/logged out): {}", tokenPreview);
                sendUnauthorizedError(response, "Invalid or expired token");
                return;
            }

            // Step 2: Validate JWT signature and claims using RSA public key
            Jwt jwt = jwtDecoder.decode(token);

            // Step 3: Additional validation (optional but recommended)
            if (jwt.getExpiresAt() != null && jwt.getExpiresAt().isBefore(java.time.Instant.now())) {
                log.warn("JWT token is expired");
                sendUnauthorizedError(response, "Token expired");
                return;
            }

            // Step 4: Set up Spring Security context
            JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("Successfully authenticated user: {} for URI: {}",
                    jwt.getSubject(), request.getRequestURI());

            filterChain.doFilter(request, response);

        } catch (JwtException e) {
            log.error("JWT validation failed: ", e);
            sendUnauthorizedError(response, "Invalid token format or signature");
        } catch (Exception e) {
            log.error("JWT Authentication filter error: ", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Authentication processing failed");
        } finally {
            // Clear security context if something went wrong
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                SecurityContextHolder.clearContext();
            }
        }
    }

    private boolean isPublicEndpoint(String uri) {
        String cleanUri = uri.split("\\?")[0]; // Remove query parameters
        String[] publicPatterns = {
                "/api/v1/auth/login",
                "/api/v1/auth/register",
                "/api/v1/auth/refresh",
                "/public/**",
                "/.well-known/jwks.json",
                "/error",
                "/actuator/health",           // Add health check endpoint
                "/swagger-ui/**",             // Add Swagger endpoints
                "/v3/api-docs/**"             // Add OpenAPI endpoints
        };

        for (String pattern : publicPatterns) {
            // FIXED: Correct parameter order - pattern first, then URI
            if (pathMatcher.match(pattern, cleanUri)) {
                log.debug("URI '{}' matches public pattern '{}'", cleanUri, pattern);
                return true;
            }
        }

        log.debug("URI '{}' is not a public endpoint", cleanUri);
        return false;
    }

    private void sendUnauthorizedError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(String.format(
                "{\"error\":\"%s\",\"timestamp\":\"%s\"}",
                message,
                java.time.Instant.now()
        ));
    }
}
