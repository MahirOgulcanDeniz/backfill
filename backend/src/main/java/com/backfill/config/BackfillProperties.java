package com.backfill.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param demoMode      enables one-click sign-in and daily sample data, and disables registration
 * @param adminEmail    creates the first administrator at startup when set together with the password
 * @param adminPassword see {@code adminEmail}
 */
@Validated
@ConfigurationProperties("backfill")
public record BackfillProperties(
        @NotNull @Size(min = 32, message = "JWT_SECRET must be set and at least 32 characters long") String jwtSecret,
        @NotNull Duration jwtTtl,
        boolean demoMode,
        String adminEmail,
        String adminPassword) {
}
