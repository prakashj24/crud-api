package com.learning.crudapi.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload to register a new account")
public record RegisterRequest(

        @Schema(example = "Ada Lovelace")
        @NotBlank(message = "name is required")
        @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
        String name,

        @Schema(example = "ada@example.com")
        @NotBlank(message = "email is required")
        @Email(message = "must be a well-formed email address")
        String email,

        @Schema(example = "P@ssw0rd123")
        @NotBlank(message = "password is required")
        @Size(min = 8, max = 72, message = "password must be between 8 and 72 characters")
        String password
) {
}
