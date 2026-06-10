package com.portfolio.devopsmonitoring.scheduler;

import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.repository.HealthCheckRepository;
import com.portfolio.devopsmonitoring.repository.MonitoredEndpointRepository;
import com.portfolio.devopsmonitoring.service.MonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
public class MonitoringScheduler {

    private static final Logger log = LoggerFactory.getLogger(MonitoringScheduler.class);

    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckRepository healthCheckRepository;
    private final MonitoringService monitoringService;
    private final Clock clock;

    public MonitoringScheduler(MonitoredEndpointRepository endpointRepository,
                               HealthCheckRepository healthCheckRepository,
                               MonitoringService monitoringService,
                               Clock clock) {
        this.endpointRepository = endpointRepository;
        this.healthCheckRepository = healthCheckRepository;
        this.monitoringService = monitoringService;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${monitoring.scheduler-delay-ms}")
    public void monitorDueEndpoints() {
        endpointRepository.findAllByEnabledTrueOrderByNameAsc().stream()
                .filter(this::isDue)
                .forEach(this::monitorSafely);
    }

    private boolean isDue(MonitoredEndpoint endpoint) {
        return healthCheckRepository.findFirstByEndpointIdOrderByCheckedAtDesc(endpoint.getId())
                .map(lastCheck -> {
                    Duration elapsed = Duration.between(lastCheck.getCheckedAt(), Instant.now(clock));
                    return elapsed.getSeconds() >= endpoint.getCheckIntervalSeconds();
                })
                .orElse(true);
    }

    private void monitorSafely(MonitoredEndpoint endpoint) {
        try {
            monitoringService.check(endpoint);
        } catch (Exception exception) {
            log.error("Scheduled check failed unexpectedly for endpointId={}", endpoint.getId(), exception);
        }
    }
}
