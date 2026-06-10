CREATE TABLE monitored_endpoints (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    url VARCHAR(2048) NOT NULL,
    expected_status_code INTEGER NOT NULL CHECK (expected_status_code BETWEEN 100 AND 599),
    enabled BOOLEAN NOT NULL,
    check_interval_seconds INTEGER NOT NULL CHECK (check_interval_seconds BETWEEN 5 AND 86400),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE health_checks (
    id UUID PRIMARY KEY,
    endpoint_id UUID NOT NULL REFERENCES monitored_endpoints(id) ON DELETE CASCADE,
    http_status_code INTEGER,
    response_time_ms BIGINT NOT NULL CHECK (response_time_ms >= 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('UP', 'DOWN', 'DEGRADED')),
    error_message VARCHAR(1000),
    checked_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_health_checks_endpoint_checked_at
    ON health_checks(endpoint_id, checked_at DESC);

CREATE INDEX idx_health_checks_status_checked_at
    ON health_checks(status, checked_at DESC);

CREATE INDEX idx_monitored_endpoints_enabled
    ON monitored_endpoints(enabled);
