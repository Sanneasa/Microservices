package com.example.trainee_assignment.services;

import com.example.trainee_assignment.dto.request.*;
import com.example.trainee_assignment.dto.response.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface AuthService {

    RegisterResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);

    AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

     FindUserResponse findUserById(Integer id);

    ResetPasswordResponse  resetPassword(Integer id,ResetPasswordRequest resetPasswordRequest);

    FindUserResponse toggleUserStatus(Integer id, EnableDisableRequest enableDisableRequest);

    Page< FindUserResponse> listUser(int  pageNumber, int pageSize);

    ResponseEntity<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response);

    TokenValidationResponse validateToken(String token);

    Mono<TokenValidationResponse> validateTokenReactive(String token);

    String  deletedUserById(Integer id);


}
