package com.example.trainee_assignment.controllers;

import com.example.trainee_assignment.dto.request.*;
import com.example.trainee_assignment.dto.response.*;
import com.example.trainee_assignment.services.AuthService;
import com.example.trainee_assignment.services.impl.TokenBlacklistService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

@RequiredArgsConstructor
@Data
@RestController
@RequestMapping("/api/v1/auth")

@Slf4j
public class AuthController {

    private final AuthService authService;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {

        RegisterResponse register = authService.register(registerRequest);

        ApiResponse<RegisterResponse> response = new ApiResponse<>();
        response.setMessage("Register successfully..");
        response.setCode(201);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(register);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {

        AuthResponse login = authService.login(loginRequest);
        ApiResponse<AuthResponse> response = new ApiResponse<>();
        response.setMessage("Login has been successfully...");
        response.setCode(201);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(login);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {

        AuthResponse refreshToken = authService.refreshToken(refreshTokenRequest);
        ApiResponse<AuthResponse> response = new ApiResponse<>();
        response.setMessage("Refresh token has been successfully...");
        response.setCode(201);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(refreshToken);

        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }

    @PutMapping("/reset-password/{user-Id}")
    public ResponseEntity<ApiResponse<ResetPasswordResponse>> resetPassword(@Valid @PathVariable("user-Id") Integer id, @RequestBody ResetPasswordRequest resetPasswordRequest) {

        ResetPasswordResponse resetPassword = authService.resetPassword(id, resetPasswordRequest);

        ApiResponse<ResetPasswordResponse> response = new ApiResponse<>();
        response.setMessage("Password reset successfully...");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(resetPassword);

        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    @GetMapping("/{user-Id}")
    public ResponseEntity<ApiResponse<FindUserResponse>> findUserById(@Valid @PathVariable("user-Id") Integer id) {


        FindUserResponse userResponse = authService.findUserById(id);
        ApiResponse<FindUserResponse> response = new ApiResponse<>();
        response.setMessage("Find user by Id has been successfully..");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(userResponse);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            authService.logout(request, response);
            return ResponseEntity.ok(Map.of(
                    "message", "Logged out successfully",
                    "timestamp", Instant.now()
            ));
        } catch (Exception e) {
            log.error("Logout error: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Logout failed",
                            "timestamp", Instant.now()
                    ));
        }
    }

    @PutMapping("/status/{user-Id}")
    public ResponseEntity<ApiResponse<FindUserResponse>> toggleUserStatus(@Valid @PathVariable("user-Id") Integer id, @RequestBody EnableDisableRequest enableDisableRequest) {

        FindUserResponse userResponse = authService.toggleUserStatus(id, enableDisableRequest);
        ApiResponse<FindUserResponse> response = new ApiResponse<>();
        response.setMessage("Enabled And Disabled has been successfully...");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(userResponse);

        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<FindUserResponse>>> listUser(
            @RequestParam(defaultValue = "0", name = "pageNumber") int pageNumber,
            @RequestParam(defaultValue = "10", name = "pageSize") int pageSize) {

        ApiResponse<Page<FindUserResponse>> response = new ApiResponse<>();
        response.setMessage("Users retrieved successfully...");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(authService.listUser(pageNumber, pageSize));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/validate-token")
    public ResponseEntity<TokenValidationResponse> validateToken(
            @RequestHeader("Authorization") String authHeader) {

        log.info("Token validation request received with header: {}",
                authHeader != null ? "Bearer ***" : "null");

        try {
            String token = extractTokenFromHeader(authHeader);
            TokenValidationResponse validation = authService.validateToken(token);

            log.info("Token validation result: valid={}, username={}",
                    validation.isValid(), validation.getUsername());

            return ResponseEntity.ok(validation);
        } catch (Exception e) {
            log.error("Token validation failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(TokenValidationResponse.invalid("Token validation failed: " + e.getMessage()));
        }
    }

    private String extractTokenFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid or missing Authorization header");
        }
        return authHeader.substring(7); // Remove "Bearer " prefix
    }

    @DeleteMapping("/deleted/{user-Id}")
    public ResponseEntity<ApiResponse<String>> deletedUserBy(@Valid @PathVariable("user-Id") Integer id) {

        String auth = authService.deletedUserById(id);
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("Deleted user has been successfully");
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(auth);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
