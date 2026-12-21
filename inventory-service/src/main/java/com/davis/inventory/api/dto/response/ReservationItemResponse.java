package com.davis.inventory.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Represents a product and its reserved quantity within a reservation.
 *
 * @param productId unique identifier of the product
 * @param quantity  quantity reserved for the product
 */
@Schema(description = "Individual item within an inventory reservation")
public record ReservationItemResponse(

        @Schema(description = "Product identifier")
        UUID productId,

        @Schema(description = "Reserved quantity", example = "5")
        int quantity

) {
}