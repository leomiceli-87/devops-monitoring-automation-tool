package com.portfolio.devopsmonitoring.service;

import com.portfolio.devopsmonitoring.domain.MonitoredEndpoint;
import com.portfolio.devopsmonitoring.dto.EndpointRequest;
import com.portfolio.devopsmonitoring.dto.EndpointResponse;
import com.portfolio.devopsmonitoring.exception.ResourceNotFoundException;
import com.portfolio.devopsmonitoring.mapper.EndpointMapper;
import com.portfolio.devopsmonitoring.repository.HealthCheckRepository;
import com.portfolio.devopsmonitoring.repository.MonitoredEndpointRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EndpointServiceTest {

    @Mock
    private MonitoredEndpointRepository endpointRepository;
    @Mock
    private HealthCheckRepository healthCheckRepository;
    @Mock
    private EndpointMapper endpointMapper;

    private EndpointService endpointService;

    @BeforeEach
    void setUp() {
        endpointService = new EndpointService(endpointRepository, healthCheckRepository, endpointMapper);
    }

    @Test
    void createsEndpointUsingMapperAndRepository() {
        EndpointRequest request = new EndpointRequest("API", "https://example.com", 200, true, 30);
        MonitoredEndpoint entity = new MonitoredEndpoint("API", "https://example.com", 200, true, 30);
        EndpointResponse expected = response(UUID.randomUUID(), "API");

        when(endpointMapper.toEntity(request)).thenReturn(entity);
        when(endpointRepository.saveAndFlush(entity)).thenReturn(entity);
        when(endpointMapper.toResponse(entity)).thenReturn(expected);

        assertThat(endpointService.create(request)).isEqualTo(expected);
    }

    @Test
    void updatesExistingEndpoint() {
        UUID id = UUID.randomUUID();
        MonitoredEndpoint entity = new MonitoredEndpoint("Old", "https://old.example.com", 200, true, 30);
        EndpointRequest request = new EndpointRequest("New", "https://new.example.com", 204, false, 60);
        EndpointResponse expected = response(id, "New");

        when(endpointRepository.findById(id)).thenReturn(Optional.of(entity));
        when(endpointMapper.toResponse(entity)).thenReturn(expected);

        EndpointResponse actual = endpointService.update(id, request);

        assertThat(actual).isEqualTo(expected);
        assertThat(entity.getName()).isEqualTo("New");
        assertThat(entity.getUrl()).isEqualTo("https://new.example.com");
        assertThat(entity.getExpectedStatusCode()).isEqualTo(204);
        assertThat(entity.isEnabled()).isFalse();
        verify(endpointRepository).flush();
    }

    @Test
    void rejectsUnknownEndpoint() {
        UUID id = UUID.randomUUID();
        when(endpointRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> endpointService.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void deletesEndpointHistoryBeforeEndpoint() {
        UUID id = UUID.randomUUID();
        MonitoredEndpoint entity = new MonitoredEndpoint("API", "https://example.com", 200, true, 30);
        when(endpointRepository.findById(id)).thenReturn(Optional.of(entity));

        endpointService.delete(id);

        verify(healthCheckRepository).deleteByEndpointId(id);
        verify(endpointRepository).delete(entity);
    }

    private EndpointResponse response(UUID id, String name) {
        return new EndpointResponse(
                id,
                name,
                "https://example.com",
                200,
                true,
                30,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }
}
