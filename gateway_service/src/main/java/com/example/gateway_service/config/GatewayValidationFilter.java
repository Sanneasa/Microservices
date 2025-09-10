package com.example.gateway_service.config;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


// Custome validation  request before authentication
// Allow all request  is valid request  return true


@Component
public class GatewayValidationFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // Add your validation logic here
        if (isValidRequest(request)) {
            return chain.filter(exchange); // continue to next filter or route
            // if request valid continue processing request
        } else {
            ServerHttpResponse response = exchange.getResponse();
            response.setStatusCode(HttpStatus.BAD_REQUEST);
            return response.setComplete();  // End the request here
            // if request invalid it stop processing return 400 bad request
        }
    }
    private boolean isValidRequest(ServerHttpRequest request) {
        return true; // For now, allow all requests
    }

    @Override
    public int getOrder() {
        return 1; // Set appropriate order
    }
}