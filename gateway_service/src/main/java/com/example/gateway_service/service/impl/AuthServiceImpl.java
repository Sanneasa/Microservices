package com.example.gateway_service.service.impl;

import com.example.gateway_service.dto.response.TokenValidationResponse;
import com.example.gateway_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtAuthenticationProvider jwtAuthenticationProvider;

    @Override
    public TokenValidationResponse validateToken(String token) {
        try {
            log.debug("Validating token: {}...", token.substring(0, Math.min(10, token.length())));

            // Create authentication token
            Authentication auth = new BearerTokenAuthenticationToken(token);

            // Validate token
            auth = jwtAuthenticationProvider.authenticate(auth);
            Jwt jwt = (Jwt) auth.getPrincipal();

            // Extract claims
            String username = jwt.getClaimAsString("id");
            String scope = jwt.getClaimAsString("scope");

            // Handle roles/authorities extraction
            List<String> roles = extractRoles(jwt);
            List<String> authorities = extractAuthorities(jwt, scope);

            log.debug("Token validated for user: {} with authorities: {}", username, authorities);

            return TokenValidationResponse.builder()
                    .valid(true)
                    .username(username)
                    .roles(roles)
                    .authorities(authorities)
                    .expiresAt(jwt.getExpiresAt() != null ? jwt.getExpiresAt().getEpochSecond() : null)
                    .build();

        } catch (JwtException e) {
            log.warn("JWT validation failed: {}", e.getMessage());
            return TokenValidationResponse.invalid("Invalid JWT: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during token validation", e);
            return TokenValidationResponse.invalid("Token validation failed");
        }
    }

    @Override
    public Mono<TokenValidationResponse> validateTokenReactive(String token) {
        return Mono.fromCallable(() -> validateToken(token))
                .onErrorReturn(TokenValidationResponse.invalid("Reactive validation failed"));
    }

    private List<String> extractRoles(Jwt jwt) {
        List<String> roles = new ArrayList<>();

        // Try to get roles from different possible claim names
        List<String> rolesList = jwt.getClaimAsStringList("roles");
        if (rolesList != null) {
            roles.addAll(rolesList);
        }

        // Also check authorities claim
        List<String> authoritiesList = jwt.getClaimAsStringList("authorities");
        if (authoritiesList != null) {
            for (String authority : authoritiesList) {
                if (authority.startsWith("ROLE_")) {
                    roles.add(authority.replace("ROLE_", ""));
                }
            }
        }

        return roles;
    }

    private List<String> extractAuthorities(Jwt jwt, String scope) {
        List<String> authorities = new ArrayList<>();

        // Add scope-based authorities
        if (scope != null && !scope.trim().isEmpty()) {
            String[] scopes = scope.split(" ");
            for (String s : scopes) {
                authorities.add("SCOPE_" + s);
            }
        }

        // Add role-based authorities
        List<String> authoritiesList = jwt.getClaimAsStringList("authorities");
        if (authoritiesList != null) {
            authorities.addAll(authoritiesList);
        }

        return authorities;
    }
}