package com.gateway.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * MongoDB Document for API users and credentials.
 */
@Document(collection = "api_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder @Setter @Getter
public class ApiUser {
    @Id
    private String id;
    private String username;
    private String password; // Hashed password (bcrypt or similar)
    private String email;
    private String apiKey;
    private int requestsPerMinute; // Rate limit configuration
    private boolean active;
    private String role; // USER, ADMIN, SERVICE
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private LocalDateTime updatedAt;
}
