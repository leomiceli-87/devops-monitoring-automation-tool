# API Examples

Set a shell variable after creating an endpoint:

```bash
BASE_URL=http://localhost:8080
ENDPOINT_ID=replace-with-created-id
```

## Create

```bash
curl -i -X POST "$BASE_URL/api/v1/endpoints" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Public API",
    "url": "https://example.com",
    "expectedStatusCode": 200,
    "enabled": true,
    "checkIntervalSeconds": 30
  }'
```

## List and Read

```bash
curl "$BASE_URL/api/v1/endpoints"
curl "$BASE_URL/api/v1/endpoints/$ENDPOINT_ID"
```

## Update

```bash
curl -X PUT "$BASE_URL/api/v1/endpoints/$ENDPOINT_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Public API",
    "url": "https://example.com",
    "expectedStatusCode": 200,
    "enabled": true,
    "checkIntervalSeconds": 60
  }'
```

## Trigger a Manual Check

```bash
curl -X POST "$BASE_URL/api/v1/endpoints/$ENDPOINT_ID/checks"
```

Example result:

```json
{
  "id": "96704131-4af0-4661-bbac-17815cc8b990",
  "endpointId": "25fc1d7b-dd25-485e-b63b-e8ee8819f542",
  "endpointName": "Public API",
  "httpStatusCode": 200,
  "responseTimeMs": 184,
  "status": "UP",
  "checkedAt": "2026-06-10T08:30:00Z"
}
```

## Query History

```bash
curl "$BASE_URL/api/v1/checks?endpointId=$ENDPOINT_ID&page=0&size=20"
curl "$BASE_URL/api/v1/checks?endpointId=$ENDPOINT_ID&status=DOWN"
```

Results are always ordered by `checkedAt` descending.

## Generate Report

```bash
curl "$BASE_URL/api/v1/reports/endpoints/$ENDPOINT_ID"
```

Example:

```json
{
  "endpointId": "25fc1d7b-dd25-485e-b63b-e8ee8819f542",
  "endpointName": "Public API",
  "totalChecks": 100,
  "uptimePercentage": 97.0,
  "downCount": 2,
  "degradedCount": 1,
  "averageResponseTimeMs": 242.65,
  "latestStatus": "UP"
}
```

## Delete

```bash
curl -i -X DELETE "$BASE_URL/api/v1/endpoints/$ENDPOINT_ID"
```

## Structured Validation Error

```json
{
  "timestamp": "2026-06-10T08:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/v1/endpoints",
  "validationErrors": {
    "url": "must be an absolute HTTP or HTTPS URL"
  }
}
```
