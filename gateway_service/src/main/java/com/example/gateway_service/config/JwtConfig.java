package com.example.gateway_service.config;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;


// Jwt config (Synchronous)  created JWTDecoder for synchronous processing
// Used by traditional spring security

@Configuration
public class JwtConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:http://localhost:8070/.well-known/jwks.json}")
    private String jwksUri;

    @Bean(name = "customJwtDecoder")
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withJwkSetUri(jwksUri).build();
    }

    // Wrap the jwtDecoder in authenticationProvider
    @Bean
    public JwtAuthenticationProvider jwtAuthenticationProvider(@Qualifier("customJwtDecoder") JwtDecoder jwtDecoder) {
        return new JwtAuthenticationProvider(jwtDecoder);
    }
}