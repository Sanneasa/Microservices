//
//package com.example.gateway_service.filter;
//
//import com.example.gateway_service.client.UserManagementClient;
//import com.example.gateway_service.dto.response.TokenValidationResponse;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.http.server.reactive.ServerHttpResponse;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.ReactiveSecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import org.springframework.web.server.WebFilter;
//import org.springframework.web.server.WebFilterChain;
//import reactor.core.publisher.Mono;
//import java.util.Collection;
//import java.util.stream.Collectors;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class AuthenticationWebFilter implements WebFilter {
//
//    private final UserManagementClient userManagementClient;
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
//        ServerHttpRequest request = exchange.getRequest();
//        String path = request.getURI().getPath();
//
//        log.debug("Processing request for path: {}", path);
//
//        if (isPublicEndpoint(path)) {
//            log.debug("Skipping authentication for public endpoint: {}", path);
//            return chain.filter(exchange);
//        }
//
//        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            log.debug("No valid Authorization header found for path: {}", path);
//            return unauthorized(exchange);
//        }
//
//        // AuthenticationWebFilter Call UserManagementClient
//        return validateTokenWithUserService(authHeader)
//                .flatMap(tokenResponse -> {
//                    if (tokenResponse.isValid()) {
//                        log.debug("Token validation successful for user: {}", tokenResponse.getUsername());
//                        Authentication authentication = createAuthentication(tokenResponse);
//
//                        // FIXED: Properly set the security context using ReactiveSecurityContextHolder
//                        return chain.filter(exchange)
//                                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
//                    } else {
//                        log.debug("Token validation failed: {}", tokenResponse.getErrorMessage());
//                        return unauthorized(exchange);
//                    }
//                })
//                .onErrorResume(ex -> {
//                    log.error("Authentication error for path: {}", path, ex);
//                    return unauthorized(exchange);
//                });
//    }
//
//
//    // Check all auth-related endpoints
//    private boolean isPublicEndpoint(String path) {
//        boolean isPublic = path.startsWith("/api/v1/auth/") ||
//                path.startsWith("/users/api/v1/auth/") ||
//                path.contains("/swagger-ui") ||
//                path.contains("/v3/api-docs") ||
//                path.equals("/.well-known/jwks.json") ||
//                path.equals("/.well-known/openid_configuration");
//
//        log.debug("Path '{}' is public: {}", path, isPublic);
//        return isPublic;
//    }
//
//    private Mono<TokenValidationResponse> validateTokenWithUserService(String authHeader) {
//        return userManagementClient.validateToken(authHeader);
//    }
//
//    private Authentication createAuthentication(TokenValidationResponse tokenResponse) {
//        Collection<SimpleGrantedAuthority> authorities = tokenResponse.getAuthorities()
//                .stream()
//                .map(SimpleGrantedAuthority::new)
//                .collect(Collectors.toList());
//
//        log.debug("Created authentication for user: {} with authorities: {}",
//                tokenResponse.getUsername(), authorities);
//
//        return new UsernamePasswordAuthenticationToken(
//                tokenResponse.getUsername(),
//                null,
//                authorities
//        );
//    }
//    private Mono<Void> unauthorized(ServerWebExchange exchange) {
//        ServerHttpResponse response = exchange.getResponse();
//        response.setStatusCode(HttpStatus.UNAUTHORIZED);
//        log.debug("Returning 401 Unauthorized for path: {}", exchange.getRequest().getURI().getPath());
//        return response.setComplete();
//    }
//}