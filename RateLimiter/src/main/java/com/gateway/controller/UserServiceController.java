package com.gateway.controller;

import com.gateway.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Dummy Backend Service 1 - User Service
 * Simulates a backend microservice
 */
@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserServiceController {

    /**
     * Get user by ID
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserById(@PathVariable String userId) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", userId);
        userData.put("name", "John Doe");
        userData.put("email", "john@example.com");
        userData.put("role", "USER");
        userData.put("createdAt", System.currentTimeMillis());

        return ResponseEntity.ok(
                ApiResponse.ok(userData, "User retrieved successfully")
        );
    }

    /**
     * List all users (with pagination)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        response.put("page", page);
        response.put("size", size);
        response.put("totalElements", 100);
        response.put("users", Map.of(
                "user1", "John Doe",
                "user2", "Jane Smith",
                "user3", "Bob Johnson"
        ));

        return ResponseEntity.ok(
                ApiResponse.ok(response, "Users retrieved successfully")
        );
    }

    /**
     * Create new user
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> createUser(@RequestBody Map<String, String> userRequest) {
        Map<String, Object> newUser = new HashMap<>(userRequest);
        newUser.put("userId", "USER_" + System.currentTimeMillis());
        newUser.put("createdAt", System.currentTimeMillis());
        newUser.put("status", "ACTIVE");

        return ResponseEntity.status(201)
                .body(ApiResponse.ok(newUser, "User created successfully"));
    }

    /**
     * Update user
     */
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUser(
            @PathVariable String userId,
            @RequestBody Map<String, String> updates) {
        Map<String, Object> updatedUser = new HashMap<>(updates);
        updatedUser.put("userId", userId);
        updatedUser.put("updatedAt", System.currentTimeMillis());

        return ResponseEntity.ok(
                ApiResponse.ok(updatedUser, "User updated successfully")
        );
    }
}
