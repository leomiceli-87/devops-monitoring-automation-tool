package com.portfolio.devopsmonitoring.mapper;

import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.dto.HealthCheckResponse;
import org.springframework.stereotype.Component;

@Component
public class HealthCheckMapper {

    public HealthCheckResponse toResponse(HealthCheck check) {
        return new HealthCheckResponse(
                check.getId(),
                check.getEndpoint().getId(),
                check.getEndpoint().getName(),
                check.getHttpStatusCode(),
                check.getResponseTimeMs(),
                check.getStatus(),
                check.getErrorMessage(),
                check.getCheckedAt()
        );
    }
}
