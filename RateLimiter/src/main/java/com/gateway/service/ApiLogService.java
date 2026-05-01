package com.gateway.service;

import com.gateway.model.ApiLog;
import com.gateway.repository.ApiLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service for logging API requests and responses
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApiLogService {

    private final ApiLogRepository apiLogRepository;

    /**
     * Log API request asynchronously
     */
    @Async
    public void logRequest(String userId, String ipAddress, String endpoint, String method,
                          int statusCode, long responseTime, String requestBody,
                          String responseBody, boolean rateLimitExceeded, String errorMessage) {
        try {
            ApiLog apiLog = ApiLog.builder()
                    .userId(userId)
                    .ipAddress(ipAddress)
                    .endpoint(endpoint)
                    .method(method)
                    .statusCode(statusCode)
                    .responseTime(responseTime)
                    .requestBody(requestBody)
                    .responseBody(responseBody)
                    .timestamp(LocalDateTime.now())
                    .rateLimitExceeded(rateLimitExceeded)
                    .errorMessage(errorMessage)
                    .build();

            apiLogRepository.save(apiLog);
            log.debug("Logged API request: {} {} (user: {}, ip: {})", method, endpoint, userId, ipAddress);
        } catch (Exception e) {
            log.error("Error logging API request: {}", e.getMessage(), e);
        }
    }

    /**
     * Get logs for a specific user
     */
    public java.util.List<ApiLog> getUserLogs(String userId) {
        return apiLogRepository.findByUserId(userId);
    }

    /**
     * Get logs for a specific IP address
     */
    public java.util.List<ApiLog> getIpLogs(String ipAddress) {
        return apiLogRepository.findByIpAddress(ipAddress);
    }

    /**
     * Get rate limit violations
     */
    public java.util.List<ApiLog> getRateLimitViolations() {
        return apiLogRepository.findByRateLimitExceeded(true);
    }

    /**
     * Get logs within time range
     */
    public java.util.List<ApiLog> getLogsBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return apiLogRepository.findByTimestampBetween(startTime, endTime);
    }
}
