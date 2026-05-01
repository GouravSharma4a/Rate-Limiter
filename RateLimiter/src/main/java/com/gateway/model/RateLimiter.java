package com.gateway.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * MongoDB Document for tracking rate limit counters using Token Bucket algorithm.
 */
@Document(collection = "rate_limiters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder @Getter @Setter
public class RateLimiter {
    @Id
    private String id; // userId or IP address
    private String identifier; // userId or IP
    private String type; // USER or IP
    private double tokens; // Current tokens available
    private double maxTokens; // Maximum tokens (capacity)
    private double refillRate; // Tokens per second
    private LocalDateTime lastRefillTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
