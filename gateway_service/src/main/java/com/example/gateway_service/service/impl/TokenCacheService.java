//package com.example.gateway_service.service.impl;
//
//import com.example.gateway_service.client.UserManagementClient;
//import com.example.gateway_service.dto.response.TokenValidationResponse;
//import com.google.common.cache.Cache;
//import lombok.RequiredArgsConstructor;
//import org.springframework.cloud.loadbalancer.cache.LoadBalancerCacheProperties;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//
//import java.util.concurrent.TimeUnit;
//
//@RequiredArgsConstructor
//@Component
//public class TokenCacheService {
//
//    private  final UserManagementClient userManagementClient;
//
//    private final Cache<String, TokenValidationResponse> tokenCache =
//            LoadBalancerCacheProperties.Caffeine.newBuilder()
//                    .maximumSize(10000)
//                    .expireAfterWrite(5, TimeUnit.MINUTES)
//                    .build();
//
//    public Mono<TokenValidationResponse> validateToken(String token) {
//        TokenValidationResponse cached = tokenCache.getIfPresent(token);
//        if (cached != null && cached.isValid()) {
//            return Mono.just(cached);
//        }
//
//        return userManagementClient.validateToken("Bearer " + token)
//                .doOnNext(response -> {
//                    if (response.isValid()) {
//                        tokenCache.put(token, response);
//                    }
//                });
//    }
//}