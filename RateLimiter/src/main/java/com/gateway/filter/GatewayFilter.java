package com.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gateway.dto.ApiResponse;
import com.gateway.service.ApiLogService;
import com.gateway.service.AuthService;
import com.gateway.service.TokenBucketRateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Gateway Filter for centralized request processing
 * Handles:
 * 1. Authentication (JWT token validation)
 * 2. Rate Limiting (Token Bucket algorithm)
 * 3. Request Logging
 * 4. Error handling
 */
@Component
@Slf4j
public class GatewayFilter extends OncePerRequestFilter {

    @Autowired
    private AuthService authService;

    @Autowired
    private TokenBucketRateLimiterService rateLimiterService;

    @Autowired
    private ApiLogService apiLogService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Endpoints that don't require authentication
    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/login",
            "/api/auth/register",
            "/health",
            "/swagger-ui",
            "/v3/api-docs"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        String userId = "ANONYMOUS";
        String endpoint = request.getRequestURI();
        String method = request.getMethod();
        String ipAddress = getClientIpAddress(request);
        boolean rateLimitExceeded = false;
        int statusCode = 200;
        String errorMessage = null;

        try {
            // Skip filter for public endpoints
            if (isPublicEndpoint(endpoint)) {
                filterChain.doFilter(request, response);
                return;
            }

            // Extract and validate JWT token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                sendErrorResponse(response, 401, "Missing or invalid Authorization header");
                rateLimitExceeded = false;
                statusCode = 401;
                errorMessage = "Missing Authorization header";
                return;
            }

            String token = authHeader.substring(7);
            Optional<String> userOptional = authService.validateTokenAndGetUser(token);

            if (userOptional.isEmpty()) {
                sendErrorResponse(response, 401, "Invalid or expired token");
                statusCode = 401;
                errorMessage = "Invalid or expired token";
                return;
            }

            userId = userOptional.get();

            // Check rate limiting using IP address
            boolean allowed = rateLimiterService.allowRequest(ipAddress, "IP");

            if (!allowed) {
                rateLimitExceeded = true;
                sendErrorResponse(response, 429, "Rate limit exceeded. Maximum 100 requests per minute.");
                statusCode = 429;
                errorMessage = "Rate limit exceeded";
                return;
            }

            // Request is allowed, proceed with filter chain
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Gateway filter error: {}", e.getMessage(), e);
            statusCode = 500;
            errorMessage = e.getMessage();
            sendErrorResponse(response, 500, "Internal server error");
        } finally {
            // Log request asynchronously
            long responseTime = System.currentTimeMillis() - startTime;
            apiLogService.logRequest(
                    userId,
                    ipAddress,
                    endpoint,
                    method,
                    statusCode,
                    responseTime,
                    null, // requestBody (can be captured in servlet wrapper)
                    null, // responseBody (can be captured in servlet wrapper)
                    rateLimitExceeded,
                    errorMessage
            );
        }
    }

    /**
     * Check if endpoint is public (doesn't require authentication)
     */
    private boolean isPublicEndpoint(String endpoint) {
        for (String publicEndpoint : PUBLIC_ENDPOINTS) {
            if (endpoint.startsWith(publicEndpoint)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] ipHeaders = {
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_X_FORWARDED_FOR",
                "HTTP_X_FORWARDED",
                "HTTP_X_MOTO_FORWARDED_FOR",
                "X-Real-IP"
        };

        for (String header : ipHeaders) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // Split by comma and get first IP (in case of proxy chain)
                return ip.split(",")[0].trim();
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * Send error response as JSON
     */
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message)
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");

        ApiResponse<Void> errorResponse = ApiResponse.error(message, statusCode);
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs");
    }
}
