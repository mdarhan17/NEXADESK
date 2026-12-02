package com.nexadesk.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record LoginRequest(

    @NotBlank
    @Email
    @Size(max = 191)
    String email,

    @NotBlank
    @Size(max = 72)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    String password

) {
    @Override
    public String toString() {
        return "LoginRequest[password=REDACTED]";
    }
}