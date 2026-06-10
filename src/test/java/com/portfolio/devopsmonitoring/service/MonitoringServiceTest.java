package com.portfolio.devopsmonitoring.service;

import com.portfolio.devopsmonitoring.config.MonitoringProperties;
import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.dto.HealthCheckResponse;
import com.portfolio.devopsmonitoring.mapper.HealthCheckMapper;
import com.portfolio.devopsmonitoring.notification.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MonitoringServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    @Mock
    private EndpointService endpointService;
    @Mock
    private HttpProbeClient probeClient;
    @Mock
    private HealthCheckRecorder recorder;
    @Mock
    private HealthCheckMapper mapper;
    @Mock
    private NotificationService notificationService;

    private MonitoringService monitoringService;

    @BeforeEach
    void setUp() {
        MonitoringProperties properties = new MonitoringProperties(
                Duration.ofSeconds(3),
                Duration.ofSeconds(5),
                1000,
                1000
        );
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        monitoringService = new MonitoringService(
                endpointService,
                probeClient,
                recorder,
                mapper,
                notificationService,
                properties,
                clock
        );
    }

    @Test
    void classifiesMatchingFastResponseAsUp() {
        MonitoredEndpoint endpoint = endpoint();
        HttpProbeResult result = new HttpProbeResult(200, 120, null);
        HealthCheck saved = healthCheck(endpoint, EndpointStatus.UP);

        when(probeClient.probe(endpoint.getUrl())).thenReturn(result);
        when(recorder.record(endpoint, result, EndpointStatus.UP, NOW)).thenReturn(saved);

        HealthCheck actual = monitoringService.check(endpoint);

        assertThat(actual).isSameAs(saved);
        verify(notificationService, never()).notifyEndpointDown(endpoint, saved);
    }

    @Test
    void classifiesSlowResponseAsDegraded() {
        MonitoredEndpoint endpoint = endpoint();
        HttpProbeResult result = new HttpProbeResult(200, 1500, null);
        HealthCheck saved = healthCheck(endpoint, EndpointStatus.DEGRADED);

        when(probeClient.probe(endpoint.getUrl())).thenReturn(result);
        when(recorder.record(endpoint, result, EndpointStatus.DEGRADED, NOW)).thenReturn(saved);

        assertThat(monitoringService.check(endpoint).getStatus()).isEqualTo(EndpointStatus.DEGRADED);
        verify(notificationService, never()).notifyEndpointDown(endpoint, saved);
    }

    @Test
    void classifiesUnexpectedStatusAsDownAndNotifies() {
        MonitoredEndpoint endpoint = endpoint();
        HttpProbeResult result = new HttpProbeResult(503, 80, null);
        HealthCheck saved = healthCheck(endpoint, EndpointStatus.DOWN);

        when(probeClient.probe(endpoint.getUrl())).thenReturn(result);
        when(recorder.record(endpoint, result, EndpointStatus.DOWN, NOW)).thenReturn(saved);

        monitoringService.check(endpoint);

        verify(notificationService).notifyEndpointDown(endpoint, saved);
    }

    @Test
    void manualCheckReturnsMappedResponse() {
        UUID endpointId = UUID.randomUUID();
        MonitoredEndpoint endpoint = endpoint();
        HttpProbeResult result = new HttpProbeResult(200, 120, null);
        HealthCheck saved = healthCheck(endpoint, EndpointStatus.UP);
        HealthCheckResponse response = new HealthCheckResponse(
                UUID.randomUUID(), endpointId, "API", 200, 120,
                EndpointStatus.UP, null, NOW
        );

        when(endpointService.getEntity(endpointId)).thenReturn(endpoint);
        when(probeClient.probe(endpoint.getUrl())).thenReturn(result);
        when(recorder.record(endpoint, result, EndpointStatus.UP, NOW)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(response);

        assertThat(monitoringService.checkNow(endpointId)).isEqualTo(response);
        verify(recorder).record(eq(endpoint), eq(result), eq(EndpointStatus.UP), eq(NOW));
    }

    private MonitoredEndpoint endpoint() {
        return new MonitoredEndpoint("API", "https://example.com/health", 200, true, 30);
    }

    private HealthCheck healthCheck(MonitoredEndpoint endpoint, EndpointStatus status) {
        return new HealthCheck(endpoint, 200, 120, status, null, NOW);
    }
}
