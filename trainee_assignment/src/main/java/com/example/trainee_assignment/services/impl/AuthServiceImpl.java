package com.example.trainee_assignment.services.impl;
import com.example.trainee_assignment.dto.mapper.AuthMapper;
import com.example.trainee_assignment.dto.request.*;
import com.example.trainee_assignment.dto.response.*;
import com.example.trainee_assignment.entRepo.RoleEntity;
import com.example.trainee_assignment.entRepo.RoleRepository;
import com.example.trainee_assignment.entRepo.UserEntity;
import com.example.trainee_assignment.entRepo.UserRepository;
import com.example.trainee_assignment.producers.UserEventPublisher;
import com.example.trainee_assignment.services.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
@Slf4j
@RequiredArgsConstructor
@Service
public class  AuthServiceImpl implements AuthService {

    private final UserEventPublisher eventPublisher;

    private final UserRepository userRepository;
    private final AuthMapper authMapper;

    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtAuthenticationProvider jwtAuthenticationProvider;
    private final DaoAuthenticationProvider daoAuthenticationProvider;

    private final JwtEncoder accessTokenJwtEncoder;
    private final JwtEncoder  refreshTokenJwtEncoder;

    private final RedisTokenService redisTokenService;

    private final TokenBlacklistService tokenBlacklistService;

    @Override
    public RegisterResponse register(RegisterRequest registerRequest) {


        // Validation userName
        if(userRepository.existsByUserName(registerRequest.getUserName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Username has already in used");
        }

        if(!registerRequest.getPassword().equals(registerRequest.getConfirmedPassword())){

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password does not match");
        }

        // Validation Password
        if(userRepository.existsByPassword(registerRequest.getPassword())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Password has already in used");
        }

        // Validation Phone Number
        if(userRepository.existsByPhoneNumber(registerRequest.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"PhoneNumber has already in used");
        }

        UserEntity  user = authMapper.fromRegisterRequest(registerRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        RoleEntity roleUser = roleRepository.findRoleUser();
        RoleEntity roleAdmin =  roleRepository.findRoleAdmin();


            // Save Roles
            List<RoleEntity>  roles =  List.of(roleUser,roleAdmin);
            user.setRoleEntityList(roles);

            // Save Users
             UserEntity saveUser = userRepository.save(user);
             eventPublisher.publishUserEvent("USER_CREATED",saveUser);

        return RegisterResponse.builder()
                    .message("You have register successfully")
                    .userName(user.getUserName())
                    .build();
        }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        log.info("Access Token :{}", accessTokenJwtEncoder);
        log.info("Refresh Token :{}", refreshTokenJwtEncoder);

        try {
            // authenticated with (userName and Password)
            Authentication auth = new UsernamePasswordAuthenticationToken(loginRequest.getUserName(), loginRequest.getPassword());
            auth = daoAuthenticationProvider.authenticate(auth);
            log.info("Auth:{}", auth.getAuthorities());

            List<String> authorities = auth.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            auth.getAuthorities()
                    .forEach(grantedAuthority ->
                            log.info("Authorities:{}", grantedAuthority.getAuthority()));

            //ROLE_USER ROLE_ADMIN
            // Extract roles and authorities properly
            String scope = auth
                    .getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(a -> a.replace("ROLE_", ""))
                    .collect(Collectors.joining(" "));

            log.info("Scope: {}", scope);

            // Generated Token  by JWtEncoder
            // 1.Define  claimSet
            // AccessToken
            Instant now = Instant.now();
            // FIXED: Use consistent expiration times
            Instant accessTokenExpiration = now.plus(15, ChronoUnit.MINUTES); // 20 minutes
            Instant refreshTokenExpiration = now.plus(7, ChronoUnit.DAYS);    // 7 days

            JwtClaimsSet accessJwtClaimSet = JwtClaimsSet.builder()
                    .id(auth.getName())
                    .subject("Access APIs")
                    .issuer(auth.getName())
                    .issuedAt(now)
                    .expiresAt(accessTokenExpiration) // Use the variable
                    .audience(List.of("gateway-service", "course-service"))
                    .claim("authorities", authorities) // For compatibility
                    .claim("isAdmin", authorities.contains("ROLE_ADMIN"))
//                    .claim("isUsers", authorities.contains("ROLE_USER"))
                    .claim("scope", scope)
                    .claim("roles", authorities)
                    .build();

            // RefreshToken
            JwtClaimsSet refreshTokenClaimSet = JwtClaimsSet.builder()
                    .id(auth.getName())
                    .subject("Refresh Token")
                    .issuer(auth.getName())
                    .issuedAt(now)
                    .expiresAt(refreshTokenExpiration) // Use the variable
                    .audience(List.of("NextJs", "HTML", "CSS"))
//                    .claim("isUsers", authorities.contains("ROLE_USER"))
                    .claim("isAdmin", authorities.contains("ROLE_ADMIN")) // FIXED: Use actual admin status
                    .claim("scope", scope)
                    .claim("roles", authorities)
                    .build();

            // Generated accessToken
            String accessToken = accessTokenJwtEncoder
                    .encode(JwtEncoderParameters.from(accessJwtClaimSet))
                    .getTokenValue();

            // Generated refreshToken
            String refreshToken = refreshTokenJwtEncoder
                    .encode(JwtEncoderParameters.from(refreshTokenClaimSet))
                    .getTokenValue();

            log.info("AccessToken : {}", accessToken);
            log.info("Refresh Token : {}", refreshToken);

            // FIXED: Store in Redis with SAME expiration times as JWT
            redisTokenService.storedToken(accessToken, auth.getName(), true, accessTokenExpiration);
            redisTokenService.storedToken(refreshToken, auth.getName(), false, refreshTokenExpiration);

            return AuthResponse.builder()
                    .tokenType("Bearer")
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        } catch (BadCredentialsException ex) {
            log.error("Authentication failed for user: {}", loginRequest.getUserName());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or Password is incorrect...");
        }
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        log.debug("Received refresh token: {}", refreshTokenRequest.getRefreshToken());

        try {
            String refreshToken = refreshTokenRequest.getRefreshToken();

            // STEP 1: Validate refresh token exists in Redis
            if (!redisTokenService.isTokenValid(refreshToken)) {
                log.warn("Refresh token not found in Redis or expired");
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
            }

            // STEP 2: Authenticate using the refresh token
            Authentication auth = new BearerTokenAuthenticationToken(refreshToken);
            auth = jwtAuthenticationProvider.authenticate(auth);
            Jwt jwt = (Jwt) auth.getPrincipal();

            Instant now = Instant.now();

            // STEP 3: Generate new access token with proper expiration
            Instant accessTokenExpiration = now.plus(20, ChronoUnit.MINUTES); // 20 minutes

            JwtClaimsSet accessJwtClaimSet = JwtClaimsSet.builder()
                    .id(jwt.getId())
                    .subject("Access APIs")
                    .issuer(jwt.getId())
                    .issuedAt(now)
                    .expiresAt(accessTokenExpiration)
                    .audience(jwt.getAudience())
                    .claim("isAdmin", jwt.getClaimAsBoolean("isAdmin")) // Get from original token
//                    .claim("isUser", jwt.getClaimAsBoolean("isUser"))
                    .claim("scope", jwt.getClaimAsString("scope"))
                    .claim("roles", jwt.getClaim("roles")) // Preserve roles
                    .build();

            String newAccessToken = accessTokenJwtEncoder
                    .encode(JwtEncoderParameters.from(accessJwtClaimSet))
                    .getTokenValue();

            // STEP 4: Store new access token in Redis - THIS WAS MISSING!
            redisTokenService.storedToken(newAccessToken, jwt.getId(), true, accessTokenExpiration);
            log.info("New access token stored in Redis for user: {}", jwt.getId());

            // STEP 5: Check if refresh token needs renewal
            Instant expired = jwt.getExpiresAt();
            long remainingDays = Duration.between(now, expired).toDays();
            log.info("Refresh token remaining days: {}", remainingDays);

            String newRefreshToken = refreshToken; // Keep existing by default

            if (remainingDays <= 1) {
                log.info("Refresh token expires soon, generating new one");

                Instant refreshTokenExpiration = now.plus(7, ChronoUnit.DAYS);

                JwtClaimsSet refreshTokenClaimSet = JwtClaimsSet.builder()
                        .id(jwt.getId())
                        .subject("Refresh Token")
                        .issuer(jwt.getId()) // Use jwt.getId() instead of auth.getName()
                        .issuedAt(now)
                        .expiresAt(refreshTokenExpiration)
                        .audience(List.of("NextJs", "HTML", "CSS"))
                        .claim("scope", jwt.getClaimAsString("scope"))
//                        .claim("isUser", jwt.getClaimAsBoolean("isUser"))
                        .claim("isAdmin", jwt.getClaimAsBoolean("isAdmin"))
                        .claim("roles", jwt.getClaim("roles"))
                        .build();

                newRefreshToken = refreshTokenJwtEncoder
                        .encode(JwtEncoderParameters.from(refreshTokenClaimSet))
                        .getTokenValue();

                // STEP 6: Replace old refresh token with new one in Redis
                redisTokenService.refreshToken(refreshToken, newRefreshToken, jwt.getId(), false, refreshTokenExpiration);
                log.info("New refresh token stored in Redis for user: {}", jwt.getId());
            }

            return AuthResponse.builder()
                    .tokenType("Bearer")
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .build();

        } catch (Exception e) {
            log.error("Refresh token validation failed", e);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token: " + e.getMessage());
        }
    }

    @Override
    public FindUserResponse findUserById(Integer id) {

        UserEntity userEntity = userRepository.findUserEntitiesById(id)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"User Id has not been found ??")
                );

        return   authMapper.toUserEntityFindUserResponse(userEntity);
    }

    @Override
    public ResetPasswordResponse resetPassword(Integer id,ResetPasswordRequest resetPasswordRequest) {


        // Valid User id not found
        UserEntity userEntity = userRepository.findUserEntitiesById(id)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"User Id has not been found ??")
                );

        // Valid  old password and new password
        if(!passwordEncoder.matches(resetPasswordRequest.getOldPassword(), userEntity.getPassword() )){

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Current password is incorrect");

        }
        if(passwordEncoder.matches(resetPasswordRequest.getNewPassword(),userEntity.getPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password must be different from current password");
        }

        userEntity.setPassword(passwordEncoder.encode(resetPasswordRequest.getNewPassword()));

        userRepository.save(userEntity);

        return ResetPasswordResponse.builder()
                .message("ResetPassword has been successfully...")
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public FindUserResponse toggleUserStatus(Integer id, EnableDisableRequest enableAndDisable) {

        // Validation Id's not found
        UserEntity  userEntity = userRepository.findUserEntitiesById(id)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"User Id's has not been found...")

                );


        // Update status directly on entity
        userEntity.setEnabled(enableAndDisable.isEnabled());

        // Save entity
            UserEntity updateUser =  userRepository.save(userEntity);

         eventPublisher.publishUserEvent("USER_UPDATED",updateUser);

        return authMapper.toUserEntityFindUserResponse(userEntity);

    }

    @Override
    public Page<FindUserResponse> listUser(int pageNumber, int pageSize) {


        Sort sortById = Sort.by(Sort.Direction.DESC, "id");
        PageRequest pageRequest = PageRequest.of(pageNumber,pageSize,sortById);

        Page<UserEntity> userEntityPage = userRepository.findAll(pageRequest);

        return  userEntityPage.map(authMapper::toUserEntityFindUserResponse);
    }

    @Override
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response) {

        try  {
            String accessToken = null;
            String refreshToken = null;
            Boolean accessTokenDeleted = false;
            Boolean refreshTokenDeleted = false;
            Boolean accessTokenBlacklisted = false;

            // Extract access token from authorization header
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                accessToken = authHeader.substring(7).trim();
                log.debug("Access token extracted for logout");
            }

            // Extract refresh token from cookie
            Cookie refreshTokenCookie = null;
            if (request.getCookies() != null) {
                refreshTokenCookie = Arrays.stream(request.getCookies())
                        .filter(cookie -> "refresh_token".equals(cookie.getName()))
                        .findFirst()
                        .orElse(null);

                if (refreshTokenCookie != null) {
                    refreshToken = refreshTokenCookie.getValue();
                    log.debug("Refresh token extracted from cookie for logout");
                }
            }

            // Check if tokens exist BEFORE deletion
            boolean accessTokenExistedBefore = false;
            boolean refreshTokenExistedBefore = false;

            if (accessToken != null && !accessToken.isEmpty()) {
                // FIXED: Use isTokenValid() method (assuming you have this method)
                accessTokenExistedBefore = redisTokenService.isTokenValid(accessToken);
                log.info("Access token exists in Redis before logout: {}", accessTokenExistedBefore);
            }

            if (refreshToken != null && !refreshToken.isEmpty()) {
                // FIXED: Use isTokenValid() method
                refreshTokenExistedBefore = redisTokenService.isTokenValid(refreshToken);
                log.info("Refresh token exists in Redis before logout: {}", refreshTokenExistedBefore);
            }

            // STEP 1 : Blacklist accessToken before deletion
            if(accessToken !=null &&  !accessToken.isEmpty()){
                try{
                    if(accessTokenBlacklisted){
                        tokenBlacklistService.blacklistToken(accessToken);
                        accessTokenBlacklisted = true;
                    }

                }catch (Exception e) {
                    log.error("Failed to blacklist access token", e);
                }
            }

            // STEP 2 : Deleted access Token from Redis
            if (accessToken != null && !accessToken.isEmpty()) {
                try {
                    redisTokenService.deleteToken(accessToken);

                    // Verify deletion by checking if token still exists
                    boolean stillExists = redisTokenService.isTokenValid(accessToken);
                    accessTokenDeleted = !stillExists; // If it doesn't exist anymore, deletion was successful

                    log.info("Access Token deletion - Existed before: {}, Deleted successfully: {}",
                            accessTokenExistedBefore, accessTokenDeleted);

                } catch (Exception e) {
                    log.error("Failed to delete access token from Redis", e);
                    accessTokenDeleted = false;
                }
            }

            //  STEP 3 Delete refresh token from Redis
            if (refreshToken != null && !refreshToken.isEmpty()) {
                try {
                    redisTokenService.deleteToken(refreshToken);

                    // Verify deletion by checking if token still exists
                    boolean stillExists = redisTokenService.isTokenValid(refreshToken);
                    refreshTokenDeleted = !stillExists; // If it doesn't exist anymore, deletion was successful

                    log.info("Refresh Token deletion - Existed before: {}, Deleted successfully: {}",
                            refreshTokenExistedBefore, refreshTokenDeleted);

                } catch (Exception e) {
                    log.error("Failed to delete refresh token from Redis", e);
                    refreshTokenDeleted = false;
                }
            }

            // STEP 4 Clear refresh token cookie
            if (refreshTokenCookie != null) {
                Cookie clearCookie = new Cookie("refresh_token", "");
                clearCookie.setPath("/");
                clearCookie.setMaxAge(0);
                clearCookie.setHttpOnly(true);
                clearCookie.setSecure(true);
//                clearCookie.setSameSite(Cookie.SameSite.STRICT);
                response.addCookie(clearCookie);
                log.info("Refresh token cookie cleared");
            }
            log.info("LOGOUT SUMMARY - Access token deleted: {}, Refresh token deleted: {}, Access token blacklisted: {}",
                    accessTokenDeleted, refreshTokenDeleted, accessTokenBlacklisted);


            // Prepare response
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("message", "Logout completed successfully");
            responseBody.put("accessTokenDeleted", accessTokenDeleted);
            responseBody.put("refreshTokenDeleted", refreshTokenDeleted);
            responseBody.put("accessTokenBlacklisted", accessTokenBlacklisted);
            responseBody.put("accessTokenExistedBefore", accessTokenExistedBefore);
            responseBody.put("refreshTokenExistedBefore", refreshTokenExistedBefore);
            responseBody.put("timestamp", Instant.now());

            return ResponseEntity.ok(responseBody);

        } catch (Exception e) {
            log.error("Logout failed with unexpected error: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Logout failed: " + e.getMessage(),
                            "timestamp", Instant.now()
                    ));
        }
    }

    @Override
    public String deletedUserById(Integer id) {


        UserEntity userEntity = userRepository.findUserEntitiesById(id)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not been found")
                );
            userRepository.delete(userEntity);

        eventPublisher.publishUserEvent("USER_DELETED",userEntity);
        return  "User has been deleted";
    }

    @Override
    public TokenValidationResponse validateToken(String token) {
        try {
            log.debug("=== TOKEN VALIDATION START ===");
            log.debug("Token length: {}", token.length());

            // Create authentication token
            Authentication auth = new BearerTokenAuthenticationToken(token);

            // Validate token
            auth = jwtAuthenticationProvider.authenticate(auth);
            Jwt jwt = (Jwt) auth.getPrincipal();

            log.debug("JWT validation successful");
            log.debug("JWT subject: {}", jwt.getSubject());
            log.debug("JWT claims: {}", jwt.getClaims());

            // Extract user information from JWT claims
            String username = extractUsername(jwt);
            String scope = jwt.getClaimAsString("scope");

            List<String> roles = extractRoles(jwt);
            List<String> authorities = extractAuthorities(jwt, scope);

            log.debug("Extracted - username: {}, roles: {}, authorities: {}", username, roles, authorities);

            TokenValidationResponse response = TokenValidationResponse.builder()
                    .valid(true)
                    .username(username)
                    .roles(roles)
                    .authorities(authorities)
                    .expiresAt(jwt.getExpiresAt() != null ? jwt.getExpiresAt().getEpochSecond() : null)
                    .build();

            log.debug("Token validation successful for user: {}", username);
            return response;

        } catch (JwtException e) {
            log.error("JWT validation failed: {}", e.getMessage());
            return TokenValidationResponse.invalid("Invalid JWT: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during token validation", e);
            return TokenValidationResponse.invalid("Token validation failed: " + e.getMessage());
        }
    }

    @Override
    public Mono<TokenValidationResponse> validateTokenReactive(String token) {
        return Mono.fromCallable(() -> validateToken(token))
                .onErrorReturn(TokenValidationResponse.invalid("Reactive validation failed"));
    }

    private String extractUsername(Jwt jwt) {
        // Try different possible username claim names
        String username = jwt.getClaimAsString("id");
        if (username != null) return username;

        username = jwt.getClaimAsString("sub");
        if (username != null) return username;

        username = jwt.getClaimAsString("preferred_username");
        if (username != null) return username;

        return jwt.getSubject(); // Fallback to subject
    }

    private List<String> extractRoles(Jwt jwt) {
        List<String> roles = new ArrayList<>();

        // Extract from roles claim
        List<String> rolesList = jwt.getClaimAsStringList("roles");
        if (rolesList != null) {
            roles.addAll(rolesList);
        }

        // Extract from authorities claim (filter ROLE_ prefixed)
        List<String> authoritiesList = jwt.getClaimAsStringList("authorities");
        if (authoritiesList != null) {
            authoritiesList.stream()
                    .filter(authority -> authority.startsWith("ROLE_"))
                    .map(authority -> authority.replace("ROLE_", ""))
                    .forEach(roles::add);
        }
        return roles;
    }

    private List<String> extractAuthorities(Jwt jwt, String scope) {
        List<String> authorities = new ArrayList<>();

        // Add scope-based authorities
        if (scope != null && !scope.trim().isEmpty()) {
            String[] scopes = scope.split(" ");
            for (String s : scopes) {
                authorities.add("SCOPE_" + s.toUpperCase());
            }
        }

        // Add all authorities from JWT
        List<String> authoritiesList = jwt.getClaimAsStringList("authorities");
        if (authoritiesList != null) {
            authorities.addAll(authoritiesList);
        }

        return authorities;
    }

}
