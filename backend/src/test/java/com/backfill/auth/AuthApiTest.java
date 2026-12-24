package com.backfill.auth;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.backfill.support.IntegrationTest;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class AuthApiTest extends IntegrationTest {

    private static final String REGISTRATION = """
            {"fullName": "Ayşe Yılmaz", "email": "Ayse@Example.com", "password": "correct-horse"}""";

    @Test
    void registeredPatientCanSignInAndUseTheToken() throws Exception {
        send("/api/auth/register", REGISTRATION)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(content().string(not(containsString("password"))));

        String session = send("/api/auth/login", """
                {"email": "ayse@example.com", "password": "correct-horse"}""")
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String bearer = "Bearer " + JsonPath.<String>read(session, "$.token");

        mvc.perform(get("/api/appointments/mine").header("Authorization", bearer)).andExpect(status().isOk());

        clock.advance(Duration.ofMinutes(59));
        mvc.perform(get("/api/appointments/mine").header("Authorization", bearer)).andExpect(status().isOk());

        clock.advance(Duration.ofSeconds(61));
        mvc.perform(get("/api/appointments/mine").header("Authorization", bearer))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void emailAddressesAreUniqueIgnoringCase() throws Exception {
        send("/api/auth/register", REGISTRATION).andExpect(status().isCreated());
        send("/api/auth/register", REGISTRATION.replace("Ayse@", "AYSE@"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_TAKEN"));
    }

    @Test
    void wrongPasswordAndUnknownEmailLookTheSame() throws Exception {
        send("/api/auth/register", REGISTRATION);
        for (String email : new String[] {"ayse@example.com", "nobody@example.com"}) {
            send("/api/auth/login", "{\"email\": \"" + email + "\", \"password\": \"wrong-password\"}")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        }
    }

    @Test
    void invalidRegistrationListsTheFields() throws Exception {
        send("/api/auth/register", """
                {"fullName": "", "email": "nope", "password": "short"}""")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(3));
    }

    private ResultActions send(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
