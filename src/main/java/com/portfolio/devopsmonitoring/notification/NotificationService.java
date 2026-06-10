package com.portfolio.devopsmonitoring.notification;

import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;

public interface NotificationService {

    void notifyEndpointDown(MonitoredEndpoint endpoint, HealthCheck healthCheck);
}
