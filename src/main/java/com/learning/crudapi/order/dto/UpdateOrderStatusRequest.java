package com.learning.crudapi.order.dto;

import com.learning.crudapi.order.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Payload to change an order's status")
public record UpdateOrderStatusRequest(

        @Schema(example = "SHIPPED")
        @NotNull(message = "status is required")
        OrderStatus status
) {
}
