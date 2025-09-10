package com.example.gateway_service.service.impl;

import com.example.gateway_service.dto.response.TokenValidationResponse;
import com.example.gateway_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
// @Service // Uncomment this and comment @Service in AuthServiceImpl to use this approach
@RequiredArgsConstructor
public class AuthServiceWebClientImpl implements AuthService {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.user-management.name:trainee-assignment}")
    private String userServiceName;

    @Override
    public TokenValidationResponse validateToken(String token) {
        try {
            return validateTokenReactive(token).block(Duration.ofSeconds(5));
        } catch (Exception e) {
            log.error("Synchronous token validation failed", e);
            return TokenValidationResponse.invalid("Validation timeout");
        }
    }

    @Override
    public Mono<TokenValidationResponse> validateTokenReactive(String token) {
        String uri = "http://" + userServiceName + "/api/v1/auth/validate-token";

        return webClientBuilder.build()
                .post()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(TokenValidationResponse.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(response -> log.debug("Token validation successful: {}", response.isValid()))
                .doOnError(error -> log.error("Token validation failed: {}", error.getMessage()))
                .onErrorReturn(TokenValidationResponse.invalid("Service call failed"));
    }
}