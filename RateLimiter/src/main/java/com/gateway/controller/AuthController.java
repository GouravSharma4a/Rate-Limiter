package com.gateway.controller;

import com.gateway.dto.ApiResponse;
import com.gateway.dto.JwtResponse;
import com.gateway.dto.LoginRequest;
import com.gateway.model.ApiUser;
import com.gateway.service.AuthService;
import com.gateway.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Authentication Controller
 * Handles user login, registration, and token management
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    /**
     * Login endpoint - returns JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> login(@RequestBody LoginRequest loginRequest) {
        try {
            Optional<String> token = authService.authenticate(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
            );

            if (token.isPresent()) {
                JwtResponse jwtResponse = new JwtResponse();
                jwtResponse.setToken(token.get());
                jwtResponse.setUsername(loginRequest.getUsername());
                jwtResponse.setExpiresIn(jwtService.getExpirationTime(token.get()));

                return ResponseEntity.ok(
                        ApiResponse.ok(jwtResponse, "Login successful")
                );
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid credentials", 401));
            }
        } catch (Exception e) {
            log.error("Login error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Login failed", 500));
        }
    }

    /**
     * Register new user endpoint
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<ApiUser>> register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email) {
        try {
            ApiUser user = authService.registerUser(username, password, email);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok(user, "User registered successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage(), 400));
        } catch (Exception e) {
            log.error("Registration error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Registration failed", 500));
        }
    }

    /**
     * Validate token endpoint
     */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(
            @RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid authorization header", 401));
            }

            String token = authHeader.substring(7);
            boolean valid = jwtService.validateToken(token) && !jwtService.isTokenExpired(token);

            return ResponseEntity.ok(ApiResponse.ok(valid, "Token validation result"));
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Validation failed", 500));
        }
    }
}
