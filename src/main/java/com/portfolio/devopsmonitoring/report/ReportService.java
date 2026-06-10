package com.portfolio.devopsmonitoring.report;

import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.dto.ReportResponse;
import com.portfolio.devopsmonitoring.repository.HealthCheckRepository;
import com.portfolio.devopsmonitoring.service.EndpointService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class ReportService {

    private final EndpointService endpointService;
    private final HealthCheckRepository healthCheckRepository;

    public ReportService(EndpointService endpointService, HealthCheckRepository healthCheckRepository) {
        this.endpointService = endpointService;
        this.healthCheckRepository = healthCheckRepository;
    }

    @Transactional(readOnly = true)
    public ReportResponse generate(UUID endpointId) {
        MonitoredEndpoint endpoint = endpointService.getEntity(endpointId);
        long total = healthCheckRepository.countByEndpointId(endpointId);
        long up = healthCheckRepository.countByEndpointIdAndStatus(endpointId, EndpointStatus.UP);
        long down = healthCheckRepository.countByEndpointIdAndStatus(endpointId, EndpointStatus.DOWN);
        long degraded = healthCheckRepository.countByEndpointIdAndStatus(
                endpointId,
                EndpointStatus.DEGRADED
        );
        double averageResponseTime = java.util.Optional.ofNullable(
                healthCheckRepository.averageResponseTimeByEndpointId(endpointId)
        ).orElse(0.0);
        EndpointStatus latestStatus = healthCheckRepository
                .findFirstByEndpointIdOrderByCheckedAtDesc(endpointId)
                .map(check -> check.getStatus())
                .orElse(null);

        return new ReportResponse(
                endpoint.getId(),
                endpoint.getName(),
                total,
                percentage(up + degraded, total),
                down,
                degraded,
                round(averageResponseTime),
                latestStatus
        );
    }

    private double percentage(long count, long total) {
        return total == 0 ? 0 : round(count * 100.0 / total);
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
