package com.portfolio.devopsmonitoring.service;

import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.dto.HealthCheckResponse;
import com.portfolio.devopsmonitoring.dto.PageResponse;
import com.portfolio.devopsmonitoring.mapper.HealthCheckMapper;
import com.portfolio.devopsmonitoring.repository.HealthCheckRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class HealthCheckHistoryService {

    private final HealthCheckRepository healthCheckRepository;
    private final HealthCheckMapper healthCheckMapper;

    public HealthCheckHistoryService(HealthCheckRepository healthCheckRepository,
                                     HealthCheckMapper healthCheckMapper) {
        this.healthCheckRepository = healthCheckRepository;
        this.healthCheckMapper = healthCheckMapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<HealthCheckResponse> find(UUID endpointId, EndpointStatus status,
                                                  int page, int size) {
        Specification<HealthCheck> specification = Specification.allOf();
        if (endpointId != null) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get("endpoint").get("id"), endpointId));
        }
        if (status != null) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get("status"), status));
        }

        Page<HealthCheckResponse> result = healthCheckRepository.findAll(
                        specification,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "checkedAt"))
                )
                .map(healthCheckMapper::toResponse);
        return PageResponse.from(result);
    }
}
