# DevOps Monitoring Automation Tool

A production-minded Java backend that monitors HTTP endpoints, stores health-check history,
generates availability reports, and exposes operational metrics. The project is intentionally
compact enough to run locally while demonstrating patterns expected from a senior Java developer.

## Technologies

- Java 21 and Spring Boot 3
- Spring Web, Validation, Data JPA, Scheduling, and Actuator
- PostgreSQL and Flyway
- OpenAPI 3 and Swagger UI
- JUnit 5, Mockito, and Testcontainers
- Maven, Docker, Docker Compose, and GitHub Actions

## Architecture

The application follows a layered architecture:

- `controller`: versioned REST resources and HTTP concerns
- `service`: application use cases and monitoring orchestration
- `domain`: JPA entities and status model
- `repository`: persistence and aggregate queries
- `dto` and `mapper`: API contracts isolated from persistence entities
- `scheduler`: interval-aware scheduled monitoring
- `notification`: alert abstraction with a logging implementation
- `report`: availability and latency reporting
- `config` and `exception`: externalized configuration and structured error handling

HTTP probes run outside database transactions. Only the resulting health check is persisted
transactionally. Reports use database aggregates rather than loading the full history into memory.
See [ARCHITECTURE.md](ARCHITECTURE.md) and
[docs/architecture.mmd](docs/architecture.mmd) for more detail.

## Main Features

- Create, read, update, and delete monitored HTTP endpoints
- Run checks automatically based on each endpoint's configured interval
- Trigger an immediate check through the REST API
- Classify results as `UP`, `DOWN`, or `DEGRADED`
- Store HTTP status, response time, error details, and check timestamp
- Browse paginated history filtered by endpoint and status
- Generate uptime, failure, degradation, latency, and latest-state reports
- Simulate DOWN alerts through an extensible `NotificationService`
- Expose readiness, liveness, health, info, and metrics through Actuator

`DOWN` means the request failed or returned an unexpected status code. `DEGRADED` means the
expected status code was returned but response time reached the configured threshold. Uptime
counts both `UP` and `DEGRADED` checks as available.

## Run with Docker Compose

Requirements: Docker Desktop or Docker Engine with Compose.

```bash
docker compose up --build
```

The application waits for PostgreSQL to become healthy, runs Flyway migrations, and starts on:

- API: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

Stop the stack with:

```bash
docker compose down
```

Use `docker compose down -v` only when the local PostgreSQL data volume should also be removed.

## Run Locally

Requirements: Java 21 and a PostgreSQL instance.

Start only PostgreSQL:

```bash
docker compose up -d postgres
```

Then run the application:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The `local` profile defaults to the database configured by Compose. Configuration can be
overridden through `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and the variables documented in
[.env.example](.env.example).

## Tests

Run unit tests and PostgreSQL integration tests:

```bash
./mvnw clean verify
```

Testcontainers starts an isolated PostgreSQL 17 container. When Docker is unavailable, the
container-backed integration suite is skipped while unit tests still run.

## Swagger

With the application running, open `http://localhost:8080/swagger-ui.html`. The raw OpenAPI
document is available at `http://localhost:8080/v3/api-docs`.

## Quick API Example

Create an endpoint:

```bash
curl -X POST http://localhost:8080/api/v1/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Example API",
    "url": "https://example.com",
    "expectedStatusCode": 200,
    "enabled": true,
    "checkIntervalSeconds": 30
  }'
```

Trigger a check and generate a report:

```bash
curl -X POST http://localhost:8080/api/v1/endpoints/{endpointId}/checks
curl http://localhost:8080/api/v1/reports/endpoints/{endpointId}
```

More requests and response examples are in [API_EXAMPLES.md](API_EXAMPLES.md).

## CI Pipeline

The GitHub Actions workflow runs on pushes to `main`/`master` and on pull requests. It:

1. Checks out the repository.
2. Installs Temurin Java 21 and enables the Maven dependency cache.
3. Runs `./mvnw --batch-mode clean verify`.
4. Builds the multi-stage Docker image.

## What This Project Demonstrates

- Clear separation between API, domain, persistence, and infrastructure concerns
- Correct use of DTOs, records, validation, transactions, and centralized errors
- Resilient HTTP monitoring with configurable timeouts and latency policy
- Relational schema ownership through versioned Flyway migrations
- Integration testing against real PostgreSQL behavior
- Container-first local operation and repeatable CI
- Extension points for Slack, email, SNS, cloud metrics, and distributed scheduling

## Future Improvements

- Authentication and role-based authorization with OAuth 2.0/OIDC
- Slack, email, or Amazon SNS notification adapters
- Retry/backoff and configurable consecutive-failure alert policies
- Prometheus/Grafana dashboards and custom Micrometer metrics
- Historical retention and partitioning for high-volume installations
- Distributed scheduler coordination for horizontally scaled deployments
- AWS ECS/Fargate deployment with RDS, CloudWatch, and SNS

The possible AWS direction is documented in [terraform/README.md](terraform/README.md); no cloud
resources or credentials are included.
