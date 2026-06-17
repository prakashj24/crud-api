package com.learning.crudapi.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Payload to place a new order")
public record CreateOrderRequest(

        @Schema(description = "One or more line items")
        @NotEmpty(message = "an order must contain at least one item")
        @Size(max = 100, message = "an order can contain at most 100 line items")
        @Valid
        List<OrderItemRequest> items
) {
}
