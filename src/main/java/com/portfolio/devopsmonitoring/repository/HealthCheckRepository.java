package com.portfolio.devopsmonitoring.repository;

import com.portfolio.devopsmonitoring.domain.HealthCheck;
import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface HealthCheckRepository extends JpaRepository<HealthCheck, UUID>,
        JpaSpecificationExecutor<HealthCheck> {

    Optional<HealthCheck> findFirstByEndpointIdOrderByCheckedAtDesc(UUID endpointId);

    long countByEndpointId(UUID endpointId);

    long countByEndpointIdAndStatus(UUID endpointId, EndpointStatus status);

    @Query("select avg(h.responseTimeMs) from HealthCheck h where h.endpoint.id = :endpointId")
    Double averageResponseTimeByEndpointId(@Param("endpointId") UUID endpointId);

    long deleteByEndpointId(UUID endpointId);
}
