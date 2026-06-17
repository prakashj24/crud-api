package com.learning.crudapi.order.dto;

import com.learning.crudapi.order.OrderItem;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "A line item within an order")
public record OrderItemResponse(
        @Schema(example = "10") Long id,
        @Schema(example = "1") Long productId,
        @Schema(example = "Mechanical Keyboard") String productName,
        @Schema(example = "129.99") BigDecimal unitPrice,
        @Schema(example = "2") int quantity,
        @Schema(example = "259.98") BigDecimal lineTotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal());
    }
}
