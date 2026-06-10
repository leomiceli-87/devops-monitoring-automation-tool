package com.portfolio.devopsmonitoring.service;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
public class HttpProbeClient {

    private final RestClient restClient;
    private final Clock clock;

    public HttpProbeClient(RestClient monitoringRestClient, Clock clock) {
        this.restClient = monitoringRestClient;
        this.clock = clock;
    }

    public HttpProbeResult probe(String url) {
        Instant startedAt = clock.instant();
        try {
            int statusCode = restClient.get()
                    .uri(url)
                    .exchange((request, response) -> response.getStatusCode().value());
            return new HttpProbeResult(statusCode, elapsedMillis(startedAt), null);
        } catch (Exception exception) {
            String message = exception.getMessage() == null
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();
            return new HttpProbeResult(null, elapsedMillis(startedAt), truncate(message));
        }
    }

    private long elapsedMillis(Instant startedAt) {
        return Math.max(0, Duration.between(startedAt, clock.instant()).toMillis());
    }

    private String truncate(String value) {
        return value.length() <= 1000 ? value : value.substring(0, 1000);
    }
}
