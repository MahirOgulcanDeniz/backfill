package com.backfill.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.backfill.support.IntegrationTest;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "backfill.demo-mode=true")
class DemoModeTest extends IntegrationTest {

    @Autowired
    private DemoResetJob resetJob;

    @BeforeEach
    void seed() {
        jdbc.update("update demo_state set last_reset_at = null");
        resetJob.resetIfStale();
    }

    @Test
    void visitorsEnterWithOneClick() throws Exception {
        for (DemoAccount account : DemoAccount.values()) {
            mvc.perform(post("/api/auth/demo").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"account\": \"" + account + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.role").value(account.role().name()));
        }
    }

    @Test
    void registrationIsClosed() throws Exception {
        mvc.perform(get("/api/config")).andExpect(jsonPath("$.demoMode").value(true));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\": \"A\", \"email\": \"a@example.com\", \"password\": \"12345678\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("REGISTRATION_DISABLED"));
    }

    @Test
    void ayseHasAppointmentsSheCanCancel() {
        assertThat(count("""
                select count(*) from appointment a join app_user u on u.id = a.patient_id
                where u.email = ? and a.status = 'BOOKED' and a.starts_at > ?::timestamptz""",
                DemoAccount.AYSE.email(), clock.instant().plus(Duration.ofHours(24)).toString())).isEqualTo(3);
    }

    @Test
    void dataIsResetOnlyWhenItIsADayOld() {
        jdbc.update("update treatment set name = 'changed by a visitor'");

        clock.advance(Duration.ofHours(23));
        resetJob.resetIfStale();
        assertThat(count("select count(*) from treatment where name = 'changed by a visitor'")).isEqualTo(5);

        clock.advance(Duration.ofHours(1));
        resetJob.resetIfStale();
        assertThat(count("select count(*) from treatment where name = 'changed by a visitor'")).isZero();
        assertThat(count("select count(*) from app_user")).isEqualTo(13);
    }
}
