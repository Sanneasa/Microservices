package com.example.gateway_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;

// ( Asynchtonous ) that created  ReactiveJWTDecoder for reactive/ none-blocking JWT processing
// Using spring WebFlux for main gateway security
@Configuration
public class ReactiveJwtConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:http://localhost:8070/.well-known/jwks.json}")
    private String jwksUri;

    @Bean(name = "reactiveJwtDecoder")
    public ReactiveJwtDecoder reactiveJwtDecoder() {
        return NimbusReactiveJwtDecoder.withJwkSetUri(jwksUri).build();
    }
}

