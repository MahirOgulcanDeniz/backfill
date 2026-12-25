package com.backfill.demo;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Restores the sample data once a day. The free host may put the application to sleep,
 * so instead of a fixed hour the age of the data is checked at startup and every 15 minutes.
 */
@Component
@ConditionalOnProperty("backfill.demo-mode")
public class DemoResetJob {

    private static final Logger log = LoggerFactory.getLogger(DemoResetJob.class);
    private static final Duration MAX_AGE = Duration.ofHours(24);

    private final JdbcTemplate jdbc;
    private final DemoSeeder seeder;
    private final Clock clock;

    DemoResetJob(JdbcTemplate jdbc, DemoSeeder seeder, Clock clock) {
        this.jdbc = jdbc;
        this.seeder = seeder;
        this.clock = clock;
    }

    @EventListener(ApplicationStartedEvent.class)
    @Scheduled(initialDelay = 15, fixedDelay = 15, timeUnit = TimeUnit.MINUTES)
    @Transactional
    public void resetIfStale() {
        Instant now = clock.instant();
        // The row lock keeps two instances from resetting at the same time during a deploy.
        Timestamp lastReset = jdbc.queryForObject(
                "SELECT last_reset_at FROM demo_state WHERE id = 1 FOR UPDATE", Timestamp.class);
        if (lastReset != null && now.isBefore(lastReset.toInstant().plus(MAX_AGE))) {
            return;
        }
        seeder.replaceAll();
        jdbc.update("UPDATE demo_state SET last_reset_at = ? WHERE id = 1", Timestamp.from(now));
        log.info("Demo data has been reset");
    }
}
