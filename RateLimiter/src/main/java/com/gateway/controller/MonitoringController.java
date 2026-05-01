package com.gateway.controller;

import com.gateway.dto.ApiResponse;
import com.gateway.service.ApiLogService;
import com.gateway.service.TokenBucketRateLimiterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Monitoring and Admin Controller
 * Provides endpoints for monitoring, rate limiting status, and admin operations
 */
@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
@Slf4j
public class MonitoringController {

    private final ApiLogService apiLogService;
    private final TokenBucketRateLimiterService rateLimiterService;

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        Map<String, String> healthStatus = new HashMap<>();
        healthStatus.put("status", "UP");
        healthStatus.put("service", "API Gateway");
        healthStatus.put("timestamp", String.valueOf(System.currentTimeMillis()));

        return ResponseEntity.ok(ApiResponse.ok(healthStatus, "Service is healthy"));
    }

    /**
     * Get rate limit status for current user/IP
     */
    @GetMapping("/rate-limit-status/{identifier}")
    public ResponseEntity<ApiResponse<Object>> getRateLimitStatus(@PathVariable String identifier) {
        try {
            TokenBucketRateLimiterService.RateLimiterStatus status = rateLimiterService.getStatus(identifier);
            return ResponseEntity.ok(ApiResponse.ok(status, "Rate limit status retrieved"));
        } catch (Exception e) {
            log.error("Error getting rate limit status: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to get rate limit status", 500));
        }
    }

    /**
     * Reset rate limiter for identifier (admin)
     */
    @PostMapping("/rate-limit-reset/{identifier}")
    public ResponseEntity<ApiResponse<String>> resetRateLimit(@PathVariable String identifier) {
        try {
            rateLimiterService.reset(identifier);
            return ResponseEntity.ok(ApiResponse.ok("Rate limit reset for: " + identifier, "Reset successful"));
        } catch (Exception e) {
            log.error("Error resetting rate limit: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to reset rate limit", 500));
        }
    }

    /**
     * Get rate limit violations
     */
    @GetMapping("/rate-limit-violations")
    public ResponseEntity<ApiResponse<Object>> getRateLimitViolations() {
        try {
            var violations = apiLogService.getRateLimitViolations();
            Map<String, Object> result = new HashMap<>();
            result.put("totalViolations", violations.size());
            result.put("violations", violations);
            return ResponseEntity.ok(ApiResponse.ok(result, "Rate limit violations retrieved"));
        } catch (Exception e) {
            log.error("Error getting rate limit violations: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to retrieve violations", 500));
        }
    }

    /**
     * Get logs for a specific user
     */
    @GetMapping("/logs/user/{userId}")
    public ResponseEntity<ApiResponse<Object>> getUserLogs(@PathVariable String userId) {
        try {
            var logs = apiLogService.getUserLogs(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("requestCount", logs.size());
            result.put("logs", logs);
            return ResponseEntity.ok(ApiResponse.ok(result, "User logs retrieved"));
        } catch (Exception e) {
            log.error("Error getting user logs: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to retrieve user logs", 500));
        }
    }

    /**
     * Get logs for a specific IP
     */
    @GetMapping("/logs/ip/{ipAddress}")
    public ResponseEntity<ApiResponse<Object>> getIpLogs(@PathVariable String ipAddress) {
        try {
            var logs = apiLogService.getIpLogs(ipAddress);
            Map<String, Object> result = new HashMap<>();
            result.put("ipAddress", ipAddress);
            result.put("requestCount", logs.size());
            result.put("logs", logs);
            return ResponseEntity.ok(ApiResponse.ok(result, "IP logs retrieved"));
        } catch (Exception e) {
            log.error("Error getting IP logs: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to retrieve IP logs", 500));
        }
    }

    /**
     * Get API gateway statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("timestamp", System.currentTimeMillis());
            stats.put("gatewayStatus", "ACTIVE");
            stats.put("rateLimitingEnabled", true);
            stats.put("authenticationEnabled", true);
            stats.put("loggingEnabled", true);

            return ResponseEntity.ok(ApiResponse.ok(stats, "Gateway statistics"));
        } catch (Exception e) {
            log.error("Error getting stats: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to retrieve statistics", 500));
        }
    }
}
