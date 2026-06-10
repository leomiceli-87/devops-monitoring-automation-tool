package com.portfolio.devopsmonitoring.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "health_checks")
public class HealthCheck {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "endpoint_id", nullable = false)
    private MonitoredEndpoint endpoint;

    @Column(name = "http_status_code")
    private Integer httpStatusCode;

    @Column(name = "response_time_ms", nullable = false)
    private long responseTimeMs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EndpointStatus status;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    protected HealthCheck() {
    }

    public HealthCheck(MonitoredEndpoint endpoint, Integer httpStatusCode, long responseTimeMs,
                       EndpointStatus status, String errorMessage, Instant checkedAt) {
        this.endpoint = endpoint;
        this.httpStatusCode = httpStatusCode;
        this.responseTimeMs = responseTimeMs;
        this.status = status;
        this.errorMessage = errorMessage;
        this.checkedAt = checkedAt;
    }

    public UUID getId() {
        return id;
    }

    public MonitoredEndpoint getEndpoint() {
        return endpoint;
    }

    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public EndpointStatus getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }
}
