package com.backfill.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.backfill.catalog.Dentist;
import com.backfill.catalog.Treatment;
import com.backfill.support.IntegrationTest;
import com.backfill.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AccessControlTest extends IntegrationTest {

    private User ayse;
    private User can;
    private Dentist dentist;
    private Treatment checkup;
    private Long appointmentOfAyse;

    @BeforeEach
    void setUp() {
        ayse = data.patient("ayse");
        can = data.patient("can");
        checkup = data.treatment("Check-up", 30);
        dentist = data.dentist("Dr. A", checkup);
        appointmentOfAyse = data.book(ayse, dentist, checkup, at(MONDAY, "14:00")).id();
    }

    @Test
    void anonymousRequestsAreRejected() throws Exception {
        for (String url : new String[] {"/api/treatments", "/api/appointments/mine", "/api/admin/dentists"}) {
            mvc.perform(get(url))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        }
    }

    @Test
    void patientsCannotUseAdminEndpoints() throws Exception {
        String[] reads = {"/api/admin/dentists", "/api/admin/treatments",
                "/api/admin/appointments?from=2030-01-07&to=2030-01-07"};
        for (String url : reads) {
            mvc.perform(get(url).with(tokens.as(ayse)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
        mvc.perform(post("/api/admin/appointments/{id}/cancel", appointmentOfAyse).with(tokens.as(ayse)))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/treatments").with(tokens.as(ayse))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"X\", \"durationMinutes\": 30, \"active\": true}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void someoneElsesAppointmentLooksLikeItDoesNotExist() throws Exception {
        mvc.perform(post("/api/appointments/{id}/cancel", appointmentOfAyse).with(tokens.as(can)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        mvc.perform(get("/api/appointments/mine").with(tokens.as(can)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void takenSlotIsReportedAsConflict() throws Exception {
        mvc.perform(post("/api/appointments").with(tokens.as(can))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dentistId\": %d, \"treatmentId\": %d, \"startsAt\": \"%s\"}"
                                .formatted(dentist.getId(), checkup.getId(), at(MONDAY, "14:15"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SLOT_TAKEN"));
    }

    @Test
    void adminSeesAndCancelsEveryAppointment() throws Exception {
        User admin = data.admin();
        mvc.perform(get("/api/admin/appointments?from=2030-01-07&to=2030-01-07").with(tokens.as(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientName").value("ayse"));
        mvc.perform(post("/api/admin/appointments/{id}/cancel", appointmentOfAyse).with(tokens.as(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void malformedRequestsAlsoCarryACode() throws Exception {
        mvc.perform(get("/api/availability?dentistId=1&treatmentId=1&date=nope").with(tokens.as(ayse)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mvc.perform(post("/api/appointments").with(tokens.as(ayse))
                        .contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void apiDocsArePublic() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/appointments']").exists());
    }
}
