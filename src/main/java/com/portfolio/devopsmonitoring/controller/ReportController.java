package com.portfolio.devopsmonitoring.controller;

import com.portfolio.devopsmonitoring.dto.ReportResponse;
import com.portfolio.devopsmonitoring.report.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/endpoints/{endpointId}")
    @Operation(summary = "Generate a monitoring report for an endpoint")
    public ReportResponse generate(@PathVariable UUID endpointId) {
        return reportService.generate(endpointId);
    }
}
