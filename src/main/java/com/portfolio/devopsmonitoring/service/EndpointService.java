package com.portfolio.devopsmonitoring.service;

import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.dto.EndpointRequest;
import com.portfolio.devopsmonitoring.dto.EndpointResponse;
import com.portfolio.devopsmonitoring.exception.ResourceNotFoundException;
import com.portfolio.devopsmonitoring.mapper.EndpointMapper;
import com.portfolio.devopsmonitoring.repository.HealthCheckRepository;
import com.portfolio.devopsmonitoring.repository.MonitoredEndpointRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class EndpointService {

    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckRepository healthCheckRepository;
    private final EndpointMapper endpointMapper;

    public EndpointService(MonitoredEndpointRepository endpointRepository,
                           HealthCheckRepository healthCheckRepository,
                           EndpointMapper endpointMapper) {
        this.endpointRepository = endpointRepository;
        this.healthCheckRepository = healthCheckRepository;
        this.endpointMapper = endpointMapper;
    }

    @Transactional
    public EndpointResponse create(EndpointRequest request) {
        return endpointMapper.toResponse(endpointRepository.saveAndFlush(endpointMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public List<EndpointResponse> findAll() {
        return endpointRepository.findAll().stream()
                .map(endpointMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EndpointResponse findById(UUID id) {
        return endpointMapper.toResponse(getEntity(id));
    }

    @Transactional
    public EndpointResponse update(UUID id, EndpointRequest request) {
        MonitoredEndpoint endpoint = getEntity(id);
        endpoint.update(
                request.name(),
                request.url(),
                request.expectedStatusCode(),
                request.enabled(),
                request.checkIntervalSeconds()
        );
        endpointRepository.flush();
        return endpointMapper.toResponse(endpoint);
    }

    @Transactional
    public void delete(UUID id) {
        MonitoredEndpoint endpoint = getEntity(id);
        healthCheckRepository.deleteByEndpointId(id);
        endpointRepository.delete(endpoint);
    }

    @Transactional(readOnly = true)
    public MonitoredEndpoint getEntity(UUID id) {
        return endpointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Monitored endpoint not found: " + id));
    }
}
