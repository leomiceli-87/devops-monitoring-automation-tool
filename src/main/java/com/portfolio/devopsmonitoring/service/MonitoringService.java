package com.portfolio.devopsmonitoring.service;

import com.portfolio.devopsmonitoring.config.MonitoringProperties;
import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.dto.HealthCheckResponse;
import com.portfolio.devopsmonitoring.mapper.HealthCheckMapper;
import com.portfolio.devopsmonitoring.notification.NotificationService;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class MonitoringService {

    private final EndpointService endpointService;
    private final HttpProbeClient probeClient;
    private final HealthCheckRecorder recorder;
    private final HealthCheckMapper healthCheckMapper;
    private final NotificationService notificationService;
    private final MonitoringProperties properties;
    private final Clock clock;

    public MonitoringService(EndpointService endpointService,
                             HttpProbeClient probeClient,
                             HealthCheckRecorder recorder,
                             HealthCheckMapper healthCheckMapper,
                             NotificationService notificationService,
                             MonitoringProperties properties,
                             Clock clock) {
        this.endpointService = endpointService;
        this.probeClient = probeClient;
        this.recorder = recorder;
        this.healthCheckMapper = healthCheckMapper;
        this.notificationService = notificationService;
        this.properties = properties;
        this.clock = clock;
    }

    public HealthCheckResponse checkNow(UUID endpointId) {
        return healthCheckMapper.toResponse(check(endpointService.getEntity(endpointId)));
    }

    public HealthCheck check(MonitoredEndpoint endpoint) {
        HttpProbeResult result = probeClient.probe(endpoint.getUrl());
        EndpointStatus status = classify(endpoint, result);
        HealthCheck healthCheck = recorder.record(endpoint, result, status, Instant.now(clock));
        if (status == EndpointStatus.DOWN) {
            notificationService.notifyEndpointDown(endpoint, healthCheck);
        }
        return healthCheck;
    }

    private EndpointStatus classify(MonitoredEndpoint endpoint, HttpProbeResult result) {
        if (result.failed() || result.statusCode() != endpoint.getExpectedStatusCode()) {
            return EndpointStatus.DOWN;
        }
        if (result.responseTimeMs() >= properties.degradedThresholdMs()) {
            return EndpointStatus.DEGRADED;
        }
        return EndpointStatus.UP;
    }
}
