package com.gateway.service;

import com.gateway.model.RateLimiter;
import com.gateway.repository.RateLimiterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Token Bucket Rate Limiter Service
 * 
 * Algorithm: Token Bucket
 * - Each user/IP has a bucket with a maximum capacity (tokens)
 * - Tokens are refilled at a constant rate (e.g., 100 tokens per minute)
 * - Each request costs 1 token
 * - If no tokens available, request is rejected (HTTP 429)
 * - Tokens are refilled based on time elapsed since last refill
 * 
 * Advantages:
 * - Handles bursts well
 * - Simple to implement
 * - Fair distribution
 * 
 * Disadvantages:
 * - Requires accurate timestamp tracking
 * - Need to manage token state in DB
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TokenBucketRateLimiterService {

    private final RateLimiterRepository rateLimiterRepository;

    @Value("${rate-limiter.default-requests-per-minute:100}")
    private int defaultRequestsPerMinute;

    @Value("${rate-limiter.burst-capacity-multiplier:1.5}")
    private double burstCapacityMultiplier;

    /**
     * Check if request is allowed for identifier (user/IP)
     * Returns true if tokens are available, false if rate limit exceeded
     */
    public synchronized boolean allowRequest(String identifier, String type) {
        try {
            RateLimiter limiter = rateLimiterRepository.findByIdentifier(identifier)
                    .orElseGet(() -> createNewRateLimiter(identifier, type));

            // Refill tokens based on time elapsed
            refillTokens(limiter);

            // Check if tokens are available
            if (limiter.getTokens() >= 1) {
                limiter.setTokens(limiter.getTokens() - 1);
                limiter.setUpdatedAt(LocalDateTime.now());
                rateLimiterRepository.save(limiter);

                log.debug("Request allowed for {}: {} tokens remaining", identifier, limiter.getTokens());
                return true;
            } else {
                log.warn("Rate limit exceeded for {}", identifier);
                return false;
            }
        } catch (Exception e) {
            log.error("Error checking rate limit for {}: {}", identifier, e.getMessage());
            // Fail open: allow request if rate limiter fails
            return true;
        }
    }

    /**
     * Get current rate limit status for identifier
     */
    public RateLimiterStatus getStatus(String identifier) {
        Optional<RateLimiter> limiter = rateLimiterRepository.findByIdentifier(identifier);

        if (limiter.isEmpty()) {
            return new RateLimiterStatus(0, 0, 0);
        }

        RateLimiter rl = limiter.get();
        refillTokens(rl);
        return new RateLimiterStatus(
                (int) rl.getTokens(),
                (int) rl.getMaxTokens(),
                (int) rl.getRefillRate()
        );
    }

    /**
     * Reset rate limiter for identifier (admin operation)
     */
    public void reset(String identifier) {
        Optional<RateLimiter> limiter = rateLimiterRepository.findByIdentifier(identifier);
        if (limiter.isPresent()) {
            RateLimiter rl = limiter.get();
            rl.setTokens(rl.getMaxTokens());
            rl.setLastRefillTime(LocalDateTime.now());
            rl.setUpdatedAt(LocalDateTime.now());
            rateLimiterRepository.save(rl);
            log.info("Rate limiter reset for {}", identifier);
        }
    }

    /**
     * Create new rate limiter for identifier
     */
    private RateLimiter createNewRateLimiter(String identifier, String type) {
        // Calculate tokens per second from requests per minute
        double tokensPerSecond = defaultRequestsPerMinute / 60.0;
        double maxTokens = defaultRequestsPerMinute * burstCapacityMultiplier;

        RateLimiter limiter = RateLimiter.builder()
                .identifier(identifier)
                .type(type)
                .tokens(maxTokens)
                .maxTokens(maxTokens)
                .refillRate(tokensPerSecond)
                .lastRefillTime(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        rateLimiterRepository.save(limiter);
        log.info("Created new rate limiter for {} (type: {})", identifier, type);
        return limiter;
    }

    /**
     * Refill tokens based on time elapsed since last refill
     * Formula: tokens += refillRate * seconds_elapsed
     * tokens = min(tokens, maxTokens) - don't exceed max
     */
    private void refillTokens(RateLimiter limiter) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastRefill = limiter.getLastRefillTime();

        if (lastRefill == null) {
            lastRefill = now;
        }

        // Calculate seconds elapsed
        long secondsElapsed = java.time.temporal.ChronoUnit.SECONDS.between(lastRefill, now);

        if (secondsElapsed > 0) {
            double tokensToAdd = limiter.getRefillRate() * secondsElapsed;
            limiter.setTokens(Math.min(limiter.getTokens() + tokensToAdd, limiter.getMaxTokens()));
            limiter.setLastRefillTime(now);
        }
    }

    /**
     * DTO for rate limit status
     */
    public static class RateLimiterStatus {
        public int availableTokens;
        public int maxTokens;
        public int refillRatePerSecond;

        public RateLimiterStatus(int availableTokens, int maxTokens, int refillRatePerSecond) {
            this.availableTokens = availableTokens;
            this.maxTokens = maxTokens;
            this.refillRatePerSecond = refillRatePerSecond;
        }
    }
}
