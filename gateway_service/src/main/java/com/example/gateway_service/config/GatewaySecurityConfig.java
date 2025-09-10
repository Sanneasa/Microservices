// Gateway Service - REMOVE AuthenticationWebFilter completely
// Comment out or delete the entire AuthenticationWebFilter class
// and remove it from your security configuration

// Gateway Service - Clean Security Configuration
package com.example.gateway_service.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
@Slf4j
public class GatewaySecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            @Qualifier("reactiveJwtDecoder") ReactiveJwtDecoder reactiveJwtDecoder) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges

                        //Users Check endpoint with proper authority checks
                        .pathMatchers(HttpMethod.POST,"/users/api/v1/auth/login/**").permitAll()
                        .pathMatchers(HttpMethod.POST,"/users/api/v1/auth/refresh/**").permitAll()
                        .pathMatchers(HttpMethod.POST,"/users/api/v1/auth/register/**").permitAll()

                        // User management endpoints - Admin only
                        .pathMatchers(HttpMethod.GET, "/users/api/v1/auth/users/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.POST, "/users/api/v1/auth/users")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.PUT, "/users/api/v1/auth/users/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        // Status endpoints - Admin only
                        .pathMatchers(HttpMethod.GET, "/users/api/v1/auth/status/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.PUT, "/users/api/v1/auth/status/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        // Delete user endpoint - Admin only
                        .pathMatchers(HttpMethod.DELETE, "/users/api/v1/auth/deleted/{userId}")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.GET, "/users/api/v1/auth/deleted/{userId}")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        // reset-password only Admin
                        .pathMatchers(HttpMethod.POST, "/users/api/v1/auth/reset-password/{user-Id}")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.PUT, "/users/api/v1/auth/reset-password/{user-Id}")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")


                        // Well-known endpoints for JWT keys
                        .pathMatchers("/.well-known/**").permitAll()

                        // Documentation
                        .pathMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // Course endpoints with proper authority checks
                        .pathMatchers(HttpMethod.GET, "/api/v1/course/**", "/courses/**")
                        .hasAnyAuthority("SCOPE_USER", "SCOPE_ADMIN", "ROLE_USER", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.POST, "/api/v1/course/**", "/courses/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.PUT, "/api/v1/course/**", "/courses/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.PUT, "/api/v1/course/{course_Id}/status", "/courses/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")

                        .pathMatchers(HttpMethod.DELETE, "/api/v1/course/**", "/courses/**")
                        .hasAnyAuthority("SCOPE_ADMIN", "ROLE_ADMIN")
                        // All other requests need authentication

                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtDecoder(reactiveJwtDecoder)
                                .jwtAuthenticationConverter(this::convertJwtToAuthentication)
                        )
                )
                .build();
    }

    private Mono<JwtAuthenticationToken> convertJwtToAuthentication(org.springframework.security.oauth2.jwt.Jwt jwtToken) {

        return Mono.fromCallable(() -> {
            log.debug("Converting JWT to authentication");
            log.debug("JWT Claims: {}", jwtToken.getClaims());
            List<String> authorities = new ArrayList<>();

            // Extract authorities from JWT claims
            List<String> jwtAuthorities = jwtToken.getClaimAsStringList("authorities");
            if (jwtAuthorities != null) {
                authorities.addAll(jwtAuthorities);
                log.debug("Added JWT authorities: {}", jwtAuthorities);
            }

            // Add scope-based authorities
            String scope = jwtToken.getClaimAsString("scope");
            if (scope != null && !scope.trim().isEmpty()) {
                String[] scopes = scope.split(" ");
                for (String s : scopes) {
                    authorities.add("SCOPE_" + s.toUpperCase());
                }
                log.debug("Added scope authorities for scope '{}': SCOPE_{}", scope, scope.toUpperCase());
            }

            // Convert Authorities to Spring Security format
            Collection<SimpleGrantedAuthority> grantedAuthorities = authorities
                    .stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
            log.debug("Final granted authorities: {}", grantedAuthorities);

            return new JwtAuthenticationToken(jwtToken, grantedAuthorities);
        });
    }
}