# Project Conventions

## Scope

These rules apply to all future changes in this repository.

## Java

- Use Java 21 language features when they improve clarity.
- Keep packages under `com.portfolio.devopsmonitoring`.
- Use records for immutable API contracts and small value objects.
- Never expose JPA entities from controllers.
- Prefer constructor injection; do not use field injection.
- Keep outbound calls outside database transactions.
- Add transactions at service boundaries and mark query-only operations as read-only.
- Store timestamps as UTC `Instant`.
- Keep error responses compatible with `ApiErrorResponse`.

## Architecture

- Controllers handle HTTP concerns only.
- Services own use cases and orchestration.
- Repositories own persistence queries.
- Mappers translate entities and DTOs explicitly.
- External notification channels implement `NotificationService`.
- Avoid cross-layer shortcuts and circular dependencies.

## Database

- Change the schema only through a new versioned Flyway migration.
- Never edit an applied migration.
- Add indexes for new history filters or frequently used joins.
- Keep Hibernate `ddl-auto` set to `validate`.

## Testing

- Add focused JUnit 5 and Mockito tests for changed service behavior.
- Add Testcontainers integration coverage for repository, Flyway, or REST persistence changes.
- Name integration tests `*IT` so Maven Failsafe executes them.
- Run `./mvnw clean verify` before submitting changes.

## API and Documentation

- Keep endpoints under `/api/v1`.
- Validate all external input.
- Update OpenAPI annotations and `API_EXAMPLES.md` when contracts change.
- Update `ARCHITECTURE.md` and the Mermaid diagram for structural changes.
- Do not commit credentials, tokens, private URLs, or generated database state.

## Delivery

- Keep the Docker image runnable as a non-root user.
- Preserve environment-based configuration across all profiles.
- Verify `docker compose up --build` for runtime-affecting changes.
- Keep GitHub Actions deterministic and free of repository secrets unless explicitly documented.
