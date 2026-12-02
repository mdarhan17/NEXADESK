package com.nexadesk.common.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTests {

    private MockMvc mvc;

    @BeforeEach
    void setup() {

        mvc = MockMvcBuilders
            .standaloneSetup(new TestController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void notFoundReturns404() throws Exception {

        mvc.perform(get("/test/missing"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message")
                .value("Ticket not found"));
    }

    @Test
    void badRequestReturns400() throws Exception {

        mvc.perform(get("/test/bad"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void duplicateReturns409() throws Exception {

        mvc.perform(get("/test/duplicate"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void validationReturns400() throws Exception {

        mvc.perform(post("/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.title")
                .value("Title is required"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {

        mvc.perform(post("/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message")
                .value("Invalid request body"));
    }

    @Test
    void internalErrorReturns500() throws Exception {

        mvc.perform(get("/test/internal"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.message")
                .value("Something went wrong. Please try again later."));
    }

    @RestController
    public static class TestController {

        @GetMapping("/test/missing")
        public String missing() {
            throw new ResourceNotFoundException(
                "Ticket not found"
            );
        }

        @GetMapping("/test/bad")
        public String bad() {
            throw new BadRequestException(
                "Invalid request"
            );
        }

        @GetMapping("/test/duplicate")
        public String duplicate() {
            throw new DuplicateResourceException(
                "Email already exists"
            );
        }

        @GetMapping("/test/internal")
        public String internal() {
            throw new IllegalStateException(
                "Private server error"
            );
        }

        @PostMapping("/test/validate")
        public String validate(
                @Valid @RequestBody TestRequest request) {
            return "Valid";
        }
    }

    public record TestRequest(
        @NotBlank(message = "Title is required")
        String title
    ) {}
}