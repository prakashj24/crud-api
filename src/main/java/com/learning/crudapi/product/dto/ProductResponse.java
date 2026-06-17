package com.learning.crudapi.product.dto;

import com.learning.crudapi.product.Product;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Outbound product view. Implements {@link Serializable} so it can be safely
 * stored in the cache.
 */
@Schema(description = "Product representation returned by the API")
public record ProductResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Mechanical Keyboard") String name,
        @Schema(example = "Hot-swappable 75% mechanical keyboard") String description,
        @Schema(example = "KB-75-BLK") String sku,
        @Schema(example = "129.99") BigDecimal price,
        @Schema(example = "50") int stockQuantity,
        @Schema(example = "Electronics") String category,
        Instant createdAt,
        Instant updatedAt
) implements Serializable {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}
