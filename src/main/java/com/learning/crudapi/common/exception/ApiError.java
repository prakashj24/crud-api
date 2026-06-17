package com.learning.crudapi.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Consistent error payload returned for every failed request. Having one shape
 * across the whole API makes clients (and learners) able to predict responses.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response body")
public record ApiError(
        @Schema(example = "2026-06-16T21:00:00Z") Instant timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String error,
        @Schema(example = "Product not found with id: 99") String message,
        @Schema(example = "/api/v1/products/99") String path,
        List<FieldViolation> fieldErrors
) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path, null);
    }

    public static ApiError of(int status, String error, String message, String path, List<FieldViolation> fieldErrors) {
        return new ApiError(Instant.now(), status, error, message, path, fieldErrors);
    }

    @Schema(description = "A single field-level validation failure")
    public record FieldViolation(
            @Schema(example = "email") String field,
            @Schema(example = "must be a well-formed email address") String message) {
    }
}
