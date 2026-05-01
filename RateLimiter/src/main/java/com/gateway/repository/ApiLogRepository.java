package com.gateway.repository;

import com.gateway.model.ApiLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for API Log operations
 */
@Repository
public interface ApiLogRepository extends MongoRepository<ApiLog, String> {
    List<ApiLog> findByUserId(String userId);
    List<ApiLog> findByIpAddress(String ipAddress);
    List<ApiLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
    List<ApiLog> findByRateLimitExceeded(boolean exceeded);
}
