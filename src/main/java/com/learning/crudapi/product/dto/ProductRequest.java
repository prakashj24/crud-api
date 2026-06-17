package com.learning.crudapi.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Payload to create or replace a product")
public record ProductRequest(

        @Schema(example = "Mechanical Keyboard")
        @NotBlank(message = "name is required")
        @Size(max = 150, message = "name must be at most 150 characters")
        String name,

        @Schema(example = "Hot-swappable 75% mechanical keyboard")
        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        @Schema(example = "KB-75-BLK")
        @NotBlank(message = "sku is required")
        @Size(max = 50, message = "sku must be at most 50 characters")
        String sku,

        @Schema(example = "129.99")
        @NotNull(message = "price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "price must have at most 2 decimal places")
        BigDecimal price,

        @Schema(example = "50")
        @NotNull(message = "stockQuantity is required")
        @PositiveOrZero(message = "stockQuantity cannot be negative")
        Integer stockQuantity,

        @Schema(example = "Electronics")
        @NotBlank(message = "category is required")
        @Size(max = 80, message = "category must be at most 80 characters")
        String category
) {
}
