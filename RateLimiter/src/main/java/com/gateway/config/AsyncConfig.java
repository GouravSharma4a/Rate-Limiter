package com.gateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Async configuration for asynchronous request logging
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    // Async configuration enabled using @EnableAsync annotation
}
