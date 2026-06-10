# Architecture

## Context

The service manages HTTP endpoints, evaluates their availability, stores immutable check results,
and exposes history and reports. It is designed as a modular monolith: simple to operate today,
with explicit interfaces around external concerns that can become adapters later.

## Component Responsibilities

| Component | Responsibility |
| --- | --- |
| Controllers | Validate HTTP input and return DTOs |
| EndpointService | Endpoint lifecycle and transactional persistence |
| MonitoringService | Probe orchestration, classification, persistence, and alert dispatch |
| HttpProbeClient | Bounded outbound HTTP calls through Spring `RestClient` |
| MonitoringScheduler | Select enabled endpoints whose interval has elapsed |
| HealthCheckHistoryService | Filtered, paginated, newest-first history |
| ReportService | Database-backed availability and latency aggregates |
| NotificationService | Port for DOWN alerts |
| Flyway | Database schema lifecycle |

## Monitoring Flow

1. The scheduler scans enabled endpoints every configured scheduler delay.
2. The latest persisted check determines whether an endpoint is due.
3. `HttpProbeClient` performs the request with connection and read timeouts.
4. `MonitoringService` classifies the result:
   - `DOWN`: network error, timeout, or unexpected HTTP status.
   - `DEGRADED`: expected HTTP status with response time at or above the threshold.
   - `UP`: expected HTTP status below the threshold.
5. `HealthCheckRecorder` persists the result in a short transaction.
6. DOWN checks are sent to `NotificationService`; the current adapter logs a structured alert.

Manual checks use the same orchestration path and therefore have identical semantics.

## Data Model

`monitored_endpoints` contains endpoint configuration and optimistic-locking metadata.
`health_checks` is an append-only history linked by `endpoint_id`. Indexes support endpoint/status
filters ordered by time. Deleting an endpoint removes its history.

All timestamps use UTC `Instant` values and PostgreSQL `TIMESTAMP WITH TIME ZONE`.

## API Boundaries

JPA entities never leave the service layer. Request and response records form a stable external
contract. Validation errors and runtime failures use a consistent `ApiErrorResponse` structure.

## Scalability Notes

The current scheduler is intentionally single-instance. Horizontal scaling requires coordination,
for example ShedLock backed by PostgreSQL or a queue-based dispatcher. Report aggregates execute
in PostgreSQL. At higher volume, health-check retention, table partitioning, and batch deletion
would be appropriate.

## Security

No credentials are committed. Runtime configuration comes from environment variables. Production
deployment should add TLS termination, authentication/authorization, outbound URL allow-listing,
network egress controls, and secret-manager integration.
