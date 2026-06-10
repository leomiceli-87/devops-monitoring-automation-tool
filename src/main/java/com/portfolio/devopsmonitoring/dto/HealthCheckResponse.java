package com.portfolio.devopsmonitoring.dto;

import com.portfolio.devopsmonitoring.domain.EndpointStatus;

import java.time.Instant;
import java.util.UUID;

public record HealthCheckResponse(
        UUID id,
        UUID endpointId,
        String endpointName,
        Integer httpStatusCode,
        long responseTimeMs,
        EndpointStatus status,
        String errorMessage,
        Instant checkedAt
) {
}
