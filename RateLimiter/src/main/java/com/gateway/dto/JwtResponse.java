package com.gateway.dto;

import lombok.*;

/**
 * DTO for JWT token response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String username;
    private long expiresIn; // in milliseconds
}
