package com.gateway.service;

import com.gateway.model.RateLimiter;
import com.gateway.repository.RateLimiterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Token Bucket Rate Limiter Service
 */
public class TokenBucketRateLimiterServiceTest {

    @Mock
    private RateLimiterRepository rateLimiterRepository;

    @InjectMocks
    private TokenBucketRateLimiterService rateLimiterService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAllowRequest_WithAvailableTokens() {
        // Arrange
        String identifier = "test-user";
        RateLimiter limiter = RateLimiter.builder()
                .identifier(identifier)
                .type("USER")
                .tokens(50)
                .maxTokens(100)
                .refillRate(1.67) // 100 per minute
                .lastRefillTime(LocalDateTime.now())
                .build();

        when(rateLimiterRepository.findByIdentifier(identifier))
                .thenReturn(Optional.of(limiter));
        when(rateLimiterRepository.save(any()))
                .thenReturn(limiter);

        // Act
        boolean result = rateLimiterService.allowRequest(identifier, "USER");

        // Assert
        assertTrue(result);
        verify(rateLimiterRepository, times(1)).save(any());
    }

    @Test
    public void testAllowRequest_NoTokensAvailable() {
        // Arrange
        String identifier = "test-user";
        RateLimiter limiter = RateLimiter.builder()
                .identifier(identifier)
                .type("USER")
                .tokens(0)
                .maxTokens(100)
                .refillRate(1.67)
                .lastRefillTime(LocalDateTime.now())
                .build();

        when(rateLimiterRepository.findByIdentifier(identifier))
                .thenReturn(Optional.of(limiter));

        // Act
        boolean result = rateLimiterService.allowRequest(identifier, "USER");

        // Assert
        assertFalse(result);
    }

    @Test
    public void testGetStatus() {
        // Arrange
        String identifier = "test-user";
        RateLimiter limiter = RateLimiter.builder()
                .identifier(identifier)
                .type("USER")
                .tokens(75.5)
                .maxTokens(100)
                .refillRate(1.67)
                .lastRefillTime(LocalDateTime.now())
                .build();

        when(rateLimiterRepository.findByIdentifier(identifier))
                .thenReturn(Optional.of(limiter));

        // Act
        TokenBucketRateLimiterService.RateLimiterStatus status = rateLimiterService.getStatus(identifier);

        // Assert
        assertNotNull(status);
        assertEquals(75, status.availableTokens);
        assertEquals(100, status.maxTokens);
    }

    @Test
    public void testReset() {
        // Arrange
        String identifier = "test-user";
        RateLimiter limiter = RateLimiter.builder()
                .identifier(identifier)
                .type("USER")
                .tokens(10)
                .maxTokens(100)
                .refillRate(1.67)
                .lastRefillTime(LocalDateTime.now())
                .build();

        when(rateLimiterRepository.findByIdentifier(identifier))
                .thenReturn(Optional.of(limiter));

        // Act
        rateLimiterService.reset(identifier);

        // Assert
        verify(rateLimiterRepository, times(1)).save(any());
    }
}
