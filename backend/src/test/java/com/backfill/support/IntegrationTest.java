package com.backfill.support;

import com.backfill.auth.TestTokens;
import com.backfill.common.ClinicTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Runs against a real PostgreSQL. All subclasses share one application context and one container. */
@SpringBootTest(properties = {
        "backfill.jwt-secret=test-secret-that-is-at-least-32-characters",
        "backfill.scheduling-enabled=false"})
@AutoConfigureMockMvc
@Import({IntegrationTest.Infrastructure.class, TestData.class, TestTokens.class})
public abstract class IntegrationTest {

    /** A Monday. The clock starts at 08:00, an hour before the test dentists open. */
    protected static final LocalDate MONDAY = LocalDate.of(2030, 1, 7);

    @TestConfiguration(proxyBeanMethods = false)
    static class Infrastructure {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17-alpine");
        }

        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(at(MONDAY, "08:00"));
        }
    }

    @Autowired
    protected MutableClock clock;

    @Autowired
    protected TestData data;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected TestTokens tokens;

    @BeforeEach
    void resetState() {
        clock.set(at(MONDAY, "08:00"));
        jdbc.execute("TRUNCATE app_user, treatment, dentist RESTART IDENTITY CASCADE");
    }

    protected static Instant at(LocalDate date, String time) {
        return date.atTime(LocalTime.parse(time)).atZone(ClinicTime.ZONE).toInstant();
    }

    protected int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    /** Releases all tasks at the same moment and returns their futures once every one has finished. */
    protected static <T> List<Future<T>> runTogether(List<Callable<T>> tasks) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(tasks.size())) {
            List<Future<T>> futures = new ArrayList<>();
            for (Callable<T> task : tasks) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            return futures;
        }
    }
}
