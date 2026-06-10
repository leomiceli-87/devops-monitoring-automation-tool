package com.portfolio.devopsmonitoring.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "monitored_endpoints")
public class MonitoredEndpoint {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(name = "expected_status_code", nullable = false)
    private int expectedStatusCode;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "check_interval_seconds", nullable = false)
    private int checkIntervalSeconds;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected MonitoredEndpoint() {
    }

    public MonitoredEndpoint(String name, String url, int expectedStatusCode, boolean enabled,
                             int checkIntervalSeconds) {
        this.name = name;
        this.url = url;
        this.expectedStatusCode = expectedStatusCode;
        this.enabled = enabled;
        this.checkIntervalSeconds = checkIntervalSeconds;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void update(String name, String url, int expectedStatusCode, boolean enabled,
                       int checkIntervalSeconds) {
        this.name = name;
        this.url = url;
        this.expectedStatusCode = expectedStatusCode;
        this.enabled = enabled;
        this.checkIntervalSeconds = checkIntervalSeconds;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public int getExpectedStatusCode() {
        return expectedStatusCode;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getCheckIntervalSeconds() {
        return checkIntervalSeconds;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
