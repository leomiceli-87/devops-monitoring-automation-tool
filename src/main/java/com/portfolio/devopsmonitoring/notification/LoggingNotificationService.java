package com.portfolio.devopsmonitoring.notification;

import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoggingNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationService.class);

    @Override
    public void notifyEndpointDown(MonitoredEndpoint endpoint, HealthCheck healthCheck) {
        log.warn("MONITORING ALERT endpointId={} name={} url={} statusCode={} responseTimeMs={} error={}",
                endpoint.getId(),
                endpoint.getName(),
                endpoint.getUrl(),
                healthCheck.getHttpStatusCode(),
                healthCheck.getResponseTimeMs(),
                healthCheck.getErrorMessage());
    }
}
