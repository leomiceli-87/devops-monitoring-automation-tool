package com.portfolio.devopsmonitoring.dto;

import com.portfolio.devopsmonitoring.domain.EndpointStatus;

import java.util.UUID;

public record ReportResponse(
        UUID endpointId,
        String endpointName,
        long totalChecks,
        double uptimePercentage,
        long downCount,
        long degradedCount,
        double averageResponseTimeMs,
        EndpointStatus latestStatus
) {
}
