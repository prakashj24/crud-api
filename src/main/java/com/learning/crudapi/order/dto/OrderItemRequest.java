package com.learning.crudapi.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "A requested product and quantity for an order")
public record OrderItemRequest(

        @Schema(example = "1")
        @NotNull(message = "productId is required")
        Long productId,

        @Schema(example = "2")
        @NotNull(message = "quantity is required")
        @Min(value = 1, message = "quantity must be at least 1")
        @Max(value = 1000, message = "quantity must be at most 1000")
        Integer quantity
) {
}
