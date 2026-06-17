package com.learning.crudapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the Swagger UI metadata and registers a "bearerAuth" scheme so the
 * UI shows an "Authorize" button for pasting a JWT.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Learning CRUD API",
                version = "1.0.0",
                description = "A production-style REST API (Users, Products, Orders) for learning "
                        + "HTTP methods, status codes, DTOs, validation, exception handling, JWT "
                        + "auth/authorization, pagination, caching, and JPA.",
                contact = @Contact(name = "Learning Project")
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Paste the accessToken returned by /api/v1/auth/login (no 'Bearer ' prefix needed)."
)
public class OpenApiConfig {
}
