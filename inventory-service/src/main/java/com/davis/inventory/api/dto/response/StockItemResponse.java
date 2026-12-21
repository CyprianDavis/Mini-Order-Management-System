package com.davis.inventory.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Represents the current inventory stock information for a product.
 *
 * @param productId        unique identifier of the product
 * @param onHandQuantity   total physical stock quantity
 * @param reservedQuantity quantity reserved for orders
 * @param availableQuantity quantity available for new reservations
 * @param version          entity version used for optimistic locking
 * @param createdAt        timestamp when the stock record was created
 * @param updatedAt        timestamp when the stock record was last updated
 */
@Schema(description = "Inventory stock information for a product")
public record StockItemResponse(

        @Schema(description = "Product identifier")
        UUID productId,

        @Schema(description = "Total physical stock quantity", example = "100")
        int onHandQuantity,

        @Schema(description = "Quantity reserved for orders", example = "20")
        int reservedQuantity,

        @Schema(description = "Quantity available for new reservations", example = "80")
        int availableQuantity,

        @Schema(description = "Optimistic locking version", example = "3")
        Long version,

        @Schema(description = "Stock record creation timestamp")
        OffsetDateTime createdAt,

        @Schema(description = "Last stock update timestamp")
        OffsetDateTime updatedAt

) {
}