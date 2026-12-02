package com.nexadesk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SwaggerSmokeTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void healthApiWorks() throws Exception {

        mvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.database")
                .value("CONNECTED"));
    }

    @Test
    void swaggerDocumentationWorks() throws Exception {

        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title")
                .value("NexaDesk API"))
            .andExpect(jsonPath("$.paths['/api/health']")
                .exists());
    }
}