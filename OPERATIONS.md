# Operations

## Runtime Configuration

| Variable | Default | Purpose |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `local` | Runtime profile |
| `DB_URL` | local PostgreSQL URL | JDBC connection |
| `DB_USERNAME` | `monitoring` locally | Database user |
| `DB_PASSWORD` | `monitoring` locally | Database password |
| `SERVER_PORT` | `8080` | HTTP port |
| `MONITORING_CONNECT_TIMEOUT` | `3s` | Outbound connection timeout |
| `MONITORING_READ_TIMEOUT` | `5s` | Outbound response timeout |
| `MONITORING_DEGRADED_THRESHOLD_MS` | `1000` | DEGRADED latency threshold |
| `MONITORING_SCHEDULER_DELAY_MS` | `1000` | Scheduler scan delay |
| `DB_POOL_SIZE` | `10` in prod | Maximum database pool size |

Use a secret manager or platform secret injection outside local development.

## Health and Diagnostics

- `/actuator/health`: overall application health
- `/actuator/health/liveness`: process liveness
- `/actuator/health/readiness`: readiness including database connectivity
- `/actuator/info`: application metadata
- `/actuator/metrics`: Micrometer metric catalog

Only `health`, `info`, and `metrics` are exposed over HTTP.

## Logs

Logs are written to standard output for container collection. DOWN alerts are emitted as structured
warning messages beginning with `MONITORING ALERT`. Unexpected scheduler failures include the
endpoint ID and stack trace.

## Database Lifecycle

Flyway runs automatically at startup. Hibernate validates the schema and never creates or mutates
tables. Back up PostgreSQL before deploying future destructive migrations.

## Common Commands

```bash
docker compose ps
docker compose logs -f app
docker compose logs -f postgres
docker compose restart app
docker compose down
```

## Production Checklist

- Replace local credentials and inject secrets securely.
- Terminate TLS at the load balancer or ingress.
- Restrict outbound destinations to prevent server-side request forgery.
- Configure database backups and restore testing.
- Configure centralized logs, metrics, alerts, and retention.
- Add scheduler coordination before running more than one application replica.
- Define JVM and container memory limits based on load testing.
