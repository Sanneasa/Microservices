package com.example.gateway_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenValidationResponse {
    private boolean valid;
    private String username;
    private List<String> roles;
    private List<String> authorities;
    private Long expiresAt;
    private String errorMessage;

    public static TokenValidationResponse invalid() {
        return TokenValidationResponse.builder()
                .valid(false)
                .build();
    }

    public static TokenValidationResponse invalid(String errorMessage) {
        return TokenValidationResponse.builder()
                .valid(false)
                .errorMessage(errorMessage)
                .build();
    }
}