package com.portfolio.devopsmonitoring.mapper;

import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.dto.EndpointRequest;
import com.portfolio.devopsmonitoring.dto.EndpointResponse;
import org.springframework.stereotype.Component;

@Component
public class EndpointMapper {

    public MonitoredEndpoint toEntity(EndpointRequest request) {
        return new MonitoredEndpoint(
                request.name(),
                request.url(),
                request.expectedStatusCode(),
                request.enabled(),
                request.checkIntervalSeconds()
        );
    }

    public EndpointResponse toResponse(MonitoredEndpoint endpoint) {
        return new EndpointResponse(
                endpoint.getId(),
                endpoint.getName(),
                endpoint.getUrl(),
                endpoint.getExpectedStatusCode(),
                endpoint.isEnabled(),
                endpoint.getCheckIntervalSeconds(),
                endpoint.getCreatedAt(),
                endpoint.getUpdatedAt()
        );
    }
}
