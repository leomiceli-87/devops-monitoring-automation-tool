package com.portfolio.devopsmonitoring.repository;

import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MonitoredEndpointRepository extends JpaRepository<MonitoredEndpoint, UUID> {

    List<MonitoredEndpoint> findAllByEnabledTrueOrderByNameAsc();
}
