package com.gateway.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * MongoDB Document for storing API request logs.
 */
@Document(collection = "api_logs")
@Data @Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiLog {
    @Id
    private String id;
    private String userId;
    private String ipAddress;
    private String endpoint;
    private String method;
    private int statusCode;
    private long responseTime; // in milliseconds
    private LocalDateTime timestamp;
    private String requestBody;
    private String responseBody;
    private boolean rateLimitExceeded;
    private String errorMessage;
}
