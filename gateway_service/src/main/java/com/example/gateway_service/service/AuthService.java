package com.example.gateway_service.service;

import com.example.gateway_service.dto.response.TokenValidationResponse;
import reactor.core.publisher.Mono;

public interface AuthService {

    TokenValidationResponse validateToken(String token);
    Mono<TokenValidationResponse> validateTokenReactive(String token);
}
