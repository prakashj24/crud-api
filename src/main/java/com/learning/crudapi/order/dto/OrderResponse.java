package com.learning.crudapi.order.dto;

import com.learning.crudapi.order.Order;
import com.learning.crudapi.order.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "An order with its line items")
public record OrderResponse(
        @Schema(example = "5") Long id,
        @Schema(example = "1") Long userId,
        @Schema(example = "ada@example.com") String userEmail,
        @Schema(example = "PENDING") OrderStatus status,
        @Schema(example = "259.98") BigDecimal totalAmount,
        List<OrderItemResponse> items,
        Instant createdAt
) {
    public static OrderResponse from(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(OrderItemResponse::from)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getEmail(),
                order.getStatus(),
                order.getTotalAmount(),
                items,
                order.getCreatedAt());
    }
}
