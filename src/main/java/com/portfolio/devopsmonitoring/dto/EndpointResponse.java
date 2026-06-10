package com.portfolio.devopsmonitoring.dto;

import java.time.Instant;
import java.util.UUID;

public record EndpointResponse(
        UUID id,
        String name,
        String url,
        int expectedStatusCode,
        boolean enabled,
        int checkIntervalSeconds,
        Instant createdAt,
        Instant updatedAt
) {
}
