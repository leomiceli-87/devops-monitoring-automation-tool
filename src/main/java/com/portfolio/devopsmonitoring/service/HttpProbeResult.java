package com.portfolio.devopsmonitoring.service;

public record HttpProbeResult(
        Integer statusCode,
        long responseTimeMs,
        String errorMessage
) {
    public boolean failed() {
        return errorMessage != null;
    }
}
