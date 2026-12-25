package com.backfill.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.backfill.support.IntegrationTest;
import org.junit.jupiter.api.Test;

class SpaConfigTest extends IntegrationTest {

    @Test
    void clientSideRoutesReturnTheApplication() throws Exception {
        mvc.perform(get("/randevularim"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("app-root")));
    }

    @Test
    void unknownFilesAndApiPathsAreNotFound() throws Exception {
        mvc.perform(get("/missing.png")).andExpect(status().isNotFound());
        mvc.perform(get("/api/missing").with(tokens.as(data.patient("ayse"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
