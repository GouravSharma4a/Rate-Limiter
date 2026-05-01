package com.gateway.repository;

import com.gateway.model.ApiUser;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for API User operations
 */
@Repository
public interface ApiUserRepository extends MongoRepository<ApiUser, String> {
    Optional<ApiUser> findByUsername(String username);
    Optional<ApiUser> findByEmail(String email);
    Optional<ApiUser> findByApiKey(String apiKey);
}
