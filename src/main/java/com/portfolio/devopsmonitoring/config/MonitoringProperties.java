package com.portfolio.devopsmonitoring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "monitoring")
public record MonitoringProperties(
        Duration connectTimeout,
        Duration readTimeout,
        long degradedThresholdMs,
        long schedulerDelayMs
) {
}
