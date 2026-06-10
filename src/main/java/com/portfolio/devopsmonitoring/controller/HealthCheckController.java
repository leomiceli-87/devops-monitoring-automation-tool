package com.portfolio.devopsmonitoring.controller;

import com.portfolio.devopsmonitoring.domain.EndpointStatus;
import com.portfolio.devopsmonitoring.dto.HealthCheckResponse;
import com.portfolio.devopsmonitoring.dto.PageResponse;
import com.portfolio.devopsmonitoring.service.HealthCheckHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/checks")
@Tag(name = "Health check history")
public class HealthCheckController {

    private final HealthCheckHistoryService historyService;

    public HealthCheckController(HealthCheckHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    @Operation(summary = "Search health check history")
    public PageResponse<HealthCheckResponse> find(
            @RequestParam(required = false) UUID endpointId,
            @RequestParam(required = false) EndpointStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return historyService.find(endpointId, status, page, size);
    }
}
