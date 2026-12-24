package com.backfill.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("backfill")
public record BackfillProperties(
        @NotNull @Size(min = 32, message = "JWT_SECRET must be set and at least 32 characters long") String jwtSecret,
        @NotNull Duration jwtTtl) {
}
