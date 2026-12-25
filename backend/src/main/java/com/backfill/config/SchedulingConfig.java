package com.backfill.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Tests turn scheduling off and call the jobs directly. */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "backfill.scheduling-enabled", matchIfMissing = true)
class SchedulingConfig {
}
