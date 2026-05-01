package com.gateway.service;

import com.gateway.model.ApiUser;
import com.gateway.repository.ApiUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Authentication service for user management and credentials validation
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final ApiUserRepository apiUserRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Authenticate user with username and password
     */
    public Optional<String> authenticate(String username, String password) {
        try {
            Optional<ApiUser> user = apiUserRepository.findByUsername(username);

            if (user.isPresent() && user.get().isActive()) {
                ApiUser apiUser = user.get();

                // Verify password
                if (passwordEncoder.matches(password, apiUser.getPassword())) {
                    // Update last login time
                    apiUser.setLastLogin(LocalDateTime.now());
                    apiUserRepository.save(apiUser);

                    // Generate JWT token
                    String token = jwtService.generateToken(username);
                    log.info("User authenticated successfully: {}", username);
                    return Optional.of(token);
                } else {
                    log.warn("Authentication failed for user {}: invalid password", username);
                }
            } else {
                log.warn("Authentication failed for user {}: user not found or inactive", username);
            }
        } catch (Exception e) {
            log.error("Authentication error for user {}: {}", username, e.getMessage());
        }

        return Optional.empty();
    }

    /**
     * Validate JWT token and get username
     */
    public Optional<String> validateTokenAndGetUser(String token) {
        try {
            if (jwtService.validateToken(token) && !jwtService.isTokenExpired(token)) {
                String username = jwtService.extractUsername(token);
                return apiUserRepository.findByUsername(username).map(u -> username);
            }
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Register new user
     */
    public ApiUser registerUser(String username, String password, String email) {
        try {
            // Check if user already exists
            if (apiUserRepository.findByUsername(username).isPresent()) {
                throw new IllegalArgumentException("User already exists: " + username);
            }

            ApiUser user = ApiUser.builder()
                    .username(username)
                    .password(passwordEncoder.encode(password))
                    .email(email)
                    .apiKey(UUID.randomUUID().toString())
                    .requestsPerMinute(100) // Default rate limit
                    .active(true)
                    .role("USER")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            ApiUser savedUser = apiUserRepository.save(user);
            log.info("User registered successfully: {}", username);
            return savedUser;
        } catch (Exception e) {
            log.error("Error registering user {}: {}", username, e.getMessage());
            throw new RuntimeException("User registration failed", e);
        }
    }

    /**
     * Get user by username
     */
    public Optional<ApiUser> getUser(String username) {
        return apiUserRepository.findByUsername(username);
    }

    /**
     * Validate API key
     */
    public Optional<ApiUser> validateApiKey(String apiKey) {
        return apiUserRepository.findByApiKey(apiKey);
    }
}
