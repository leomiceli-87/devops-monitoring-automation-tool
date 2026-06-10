package com.portfolio.devopsmonitoring.service;

import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.repository.HealthCheckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class HealthCheckRecorder {

    private final HealthCheckRepository healthCheckRepository;

    public HealthCheckRecorder(HealthCheckRepository healthCheckRepository) {
        this.healthCheckRepository = healthCheckRepository;
    }

    @Transactional
    public HealthCheck record(MonitoredEndpoint endpoint, HttpProbeResult result,
                              EndpointStatus status, Instant checkedAt) {
        HealthCheck check = new HealthCheck(
                endpoint,
                result.statusCode(),
                result.responseTimeMs(),
                status,
                result.errorMessage(),
                checkedAt
        );
        return healthCheckRepository.save(check);
    }
}
