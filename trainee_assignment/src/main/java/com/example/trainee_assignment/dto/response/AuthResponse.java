package com.example.trainee_assignment.dto.response;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {

    private String tokenType;

    private  String accessToken;

    private  String refreshToken;


}
