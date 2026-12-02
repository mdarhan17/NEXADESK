package com.nexadesk.auth;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointRemainsPublic() throws Exception {

        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk());
    }

    @Test
    void swaggerDocumentationRemainsPublic() throws Exception {

        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk());
    }

    @Test
    void anonymousRequestsAreRejectedWithoutSession()
            throws Exception {

        var result = mockMvc.perform(
            get("/api/security-test/protected")
        )
        .andExpect(status().isUnauthorized())
        .andExpect(header().string(
            "WWW-Authenticate", "Bearer"
        ))
        .andExpect(jsonPath("$.status").value(401))
        .andReturn();

        assertThat(
            result.getRequest().getSession(false)
        ).isNull();
    }

    @Test
    void anonymousPostRequestsAreRejected()
            throws Exception {

        mockMvc.perform(
            post("/api/security-test/protected")
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void authenticatedRequestPassesSecurityFilter()
            throws Exception {

        mockMvc.perform(
            get("/api/security-test/protected")
        )
        .andExpect(status().isNotFound());
    }
}