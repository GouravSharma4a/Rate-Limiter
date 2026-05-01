package com.gateway.controller;

import com.gateway.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Dummy Backend Service 2 - Order Service
 * Simulates another backend microservice
 */
@RestController
@RequestMapping("/api/orders")
@Slf4j
public class OrderServiceController {

    /**
     * Get order by ID
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOrderById(@PathVariable String orderId) {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("orderId", orderId);
        orderData.put("userId", "USER_123");
        orderData.put("totalAmount", 99.99);
        orderData.put("status", "COMPLETED");
        orderData.put("createdAt", System.currentTimeMillis());
        orderData.put("items", Map.of(
                "item1", "Product A",
                "item2", "Product B"
        ));

        return ResponseEntity.ok(
                ApiResponse.ok(orderData, "Order retrieved successfully")
        );
    }

    /**
     * List orders for user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserOrders(@PathVariable String userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("totalOrders", 5);
        response.put("orders", Map.of(
                "ORDER_001", "COMPLETED",
                "ORDER_002", "PENDING",
                "ORDER_003", "SHIPPED"
        ));

        return ResponseEntity.ok(
                ApiResponse.ok(response, "Orders retrieved successfully")
        );
    }

    /**
     * Create new order
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> createOrder(
            @RequestParam String userId,
            @RequestBody Map<String, Object> orderRequest) {
        Map<String, Object> newOrder = new HashMap<>(orderRequest);
        newOrder.put("orderId", "ORDER_" + System.currentTimeMillis());
        newOrder.put("userId", userId);
        newOrder.put("status", "PENDING");
        newOrder.put("createdAt", System.currentTimeMillis());

        return ResponseEntity.status(201)
                .body(ApiResponse.ok(newOrder, "Order created successfully"));
    }

    /**
     * Update order status
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateOrderStatus(
            @PathVariable String orderId,
            @RequestParam String status) {
        Map<String, Object> updatedOrder = new HashMap<>();
        updatedOrder.put("orderId", orderId);
        updatedOrder.put("status", status);
        updatedOrder.put("updatedAt", System.currentTimeMillis());

        return ResponseEntity.ok(
                ApiResponse.ok(updatedOrder, "Order status updated successfully")
        );
    }
}
