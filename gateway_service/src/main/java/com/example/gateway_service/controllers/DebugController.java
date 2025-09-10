package com.example.gateway_service.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


//Can the gateway successfully reach and retrieve cryptographic keys from the auth server's JWKS endpoint?"
@RestController
@RequiredArgsConstructor
@Slf4j
public class DebugController {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:http://localhost:8070/.well-known/jwks.json}")
    private String jwksUri;

    @GetMapping("/debug/test-jwk-connection")
    public Mono<String> testJwkConnection() {
        log.info("Testing connection to JWKS URI: {}", jwksUri);

        return WebClient.create()
                .get()
                .uri(jwksUri)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(result -> log.info("Successfully fetched JWK Set: {}", result))
                .doOnError(error -> log.error("Failed to fetch JWK Set: {}", error.getMessage()))
                .onErrorReturn("Failed to connect to JWK endpoint: " + jwksUri);
    }
}