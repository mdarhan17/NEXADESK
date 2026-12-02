package com.nexadesk.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "nexadesk.security.registration-enabled=false"
})
@AutoConfigureMockMvc
class RegistrationDisabledTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicRegistrationIsUnavailableWhenDisabled()
            throws Exception {

        mockMvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content("{}")
        )
        .andExpect(status().isNotFound());
    }
}