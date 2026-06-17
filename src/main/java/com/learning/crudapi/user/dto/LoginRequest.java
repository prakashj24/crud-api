package com.learning.crudapi.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Payload to authenticate and receive a JWT")
public record LoginRequest(

        @Schema(example = "ada@example.com")
        @NotBlank(message = "email is required")
        @Email(message = "must be a well-formed email address")
        String email,

        @Schema(example = "P@ssw0rd123")
        @NotBlank(message = "password is required")
        String password
) {
}
