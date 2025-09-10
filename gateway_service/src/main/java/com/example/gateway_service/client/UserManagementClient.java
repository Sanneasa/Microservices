package com.example.gateway_service.client;

import com.example.gateway_service.dto.response.TokenValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
@Component
@RequiredArgsConstructor
@Slf4j

//To validate a token by sending it to an external user management service and receiving a response indicating whether the token is valid
public class UserManagementClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.user-management.name:trainee-assignment}")
    private String userServiceName;

    public Mono<TokenValidationResponse> validateToken(String authHeader) {
        WebClient webClient = webClientBuilder.build();

        String baseUrl = "http://" + userServiceName;
        String validateTokenUrl = baseUrl + "/api/v1/auth/validate-token";
        log.debug("Validating token with URL: {}", validateTokenUrl);

        return webClient.post()
                .uri(validateTokenUrl)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
//                .onStatus(HttpStatus::isError, response -> {
//                    log.warn("Token validation failed with status: {}", response.statusCode());
//                    return Mono.error(new RuntimeException("Token validation failed"));
//                })
                .bodyToMono(TokenValidationResponse.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(response -> log.debug("Token validation response: {}", response.isValid()))
                .doOnError(error -> log.error("Token validation error: {}", error.getMessage()))
                .onErrorReturn(TokenValidationResponse.invalid());
    }

}