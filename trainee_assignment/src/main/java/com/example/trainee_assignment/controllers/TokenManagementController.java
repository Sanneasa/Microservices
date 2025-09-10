//package com.example.trainee_assignment.controllers;
//
//import com.example.trainee_assignment.services.impl.RedisTokenService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.Instant;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/admin/tokens")
//@RequiredArgsConstructor
//@PreAuthorize("hasRole('ADMIN')")
//public class TokenManagementController {
//
//    private final RedisTokenService redisTokenService;
//
//    @GetMapping("/count")
//    public ResponseEntity<Map<String, Object>> getActiveTokensCount() {
//        long count = redisTokenService.getActiveTokenCount();
//        return ResponseEntity.ok(Map.of(
//                "activeTokens", count,
//                "timestamp", Instant.now()
//        ));
//    }
//    @DeleteMapping("/users/{userId}")
//    public ResponseEntity<Map<String, String>> invalidateUserTokens(@PathVariable String userId) {
//        redisTokenService.deletedAllUserToken(userId);
//        return ResponseEntity.ok(Map.of(
//                "message", "All tokens invalidated for user: " + userId
//        ));
//    }
//
//    @PostMapping("/cleanup")
//    public ResponseEntity<Map<String, String>> cleanupExpiredTokens() {
//        redisTokenService.cleanupExpirationToken();
//        return ResponseEntity.ok(Map.of(
//                "message", "Expired tokens cleaned up"
//        ));
//    }
//}
