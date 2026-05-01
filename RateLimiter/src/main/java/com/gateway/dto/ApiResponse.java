package com.gateway.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * DTO for API response wrapper
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private int statusCode;

    @JsonProperty("timestamp")
    @Builder.Default // Ensures Builder also uses this default value
    private long timestamp = System.currentTimeMillis();

    // Fix: Manually add the 4-argument constructor used by your static methods
    public ApiResponse(boolean success, String message, T data, int statusCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.statusCode = statusCode;
        this.timestamp = System.currentTimeMillis(); // Initialize timestamp here too
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, message, data, 200);
    }

    public static <T> ApiResponse<T> error(String message, int statusCode) {
        return new ApiResponse<>(false, message, null, statusCode);
    }
}
