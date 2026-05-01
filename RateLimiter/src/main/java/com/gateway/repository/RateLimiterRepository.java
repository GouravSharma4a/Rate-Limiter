package com.gateway.repository;

import com.gateway.model.RateLimiter;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Rate Limiter operations
 */
@Repository
public interface RateLimiterRepository extends MongoRepository<RateLimiter, String> {
    Optional<RateLimiter> findByIdentifier(String identifier);
}
