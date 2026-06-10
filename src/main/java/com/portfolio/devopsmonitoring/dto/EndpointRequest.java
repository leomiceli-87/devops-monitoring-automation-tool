package com.portfolio.devopsmonitoring.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EndpointRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 2048)
        @Pattern(regexp = "^https?://.+", message = "must be an absolute HTTP or HTTPS URL") String url,
        @Min(100) @Max(599) int expectedStatusCode,
        @NotNull Boolean enabled,
        @Min(5) @Max(86400) int checkIntervalSeconds
) {
}
