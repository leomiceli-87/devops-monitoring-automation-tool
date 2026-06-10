package com.portfolio.devopsmonitoring.controller;

import com.portfolio.devopsmonitoring.dto.EndpointRequest;
import com.portfolio.devopsmonitoring.dto.EndpointResponse;
import com.portfolio.devopsmonitoring.dto.HealthCheckResponse;
import com.portfolio.devopsmonitoring.service.EndpointService;
import com.portfolio.devopsmonitoring.service.MonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/endpoints")
@Tag(name = "Monitored endpoints")
public class EndpointController {

    private final EndpointService endpointService;
    private final MonitoringService monitoringService;

    public EndpointController(EndpointService endpointService, MonitoringService monitoringService) {
        this.endpointService = endpointService;
        this.monitoringService = monitoringService;
    }

    @PostMapping
    @Operation(summary = "Create a monitored endpoint")
    public ResponseEntity<EndpointResponse> create(@Valid @RequestBody EndpointRequest request) {
        EndpointResponse response = endpointService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "List all monitored endpoints")
    public List<EndpointResponse> findAll() {
        return endpointService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a monitored endpoint")
    public EndpointResponse findById(@PathVariable UUID id) {
        return endpointService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a monitored endpoint")
    public EndpointResponse update(@PathVariable UUID id,
                                   @Valid @RequestBody EndpointRequest request) {
        return endpointService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a monitored endpoint and its history")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        endpointService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/checks")
    @Operation(summary = "Run an immediate health check")
    public ResponseEntity<HealthCheckResponse> checkNow(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(monitoringService.checkNow(id));
    }
}
