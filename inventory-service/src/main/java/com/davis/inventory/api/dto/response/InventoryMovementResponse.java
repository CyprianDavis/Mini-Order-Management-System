package com.davis.inventory.api.dto.response;

import com.davis.inventory.domain.InventoryMovementType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Represents an inventory movement record for auditing stock changes.
 *
 * @param id             unique identifier of the movement
 * @param eventId        unique identifier used for movement idempotency
 * @param productId      identifier of the affected product
 * @param reservationId  associated reservation, if applicable
 * @param movementType   type of inventory movement
 * @param onHandDelta    change in physical stock quantity
 * @param reservedDelta  change in reserved stock quantity
 * @param reason         explanation for the movement
 * @param createdAt      timestamp when the movement was recorded
 */
@Schema(description = "Inventory stock movement and audit information")
public record InventoryMovementResponse(

        @Schema(description = "Movement identifier")
        UUID id,

        @Schema(description = "Unique movement event identifier")
        UUID eventId,

        @Schema(description = "Affected product identifier")
        UUID productId,

        @Schema(description = "Associated reservation identifier")
        UUID reservationId,

        @Schema(description = "Type of inventory movement")
        InventoryMovementType movementType,

        @Schema(description = "Change in on-hand quantity", example = "-3")
        int onHandDelta,

        @Schema(description = "Change in reserved quantity", example = "0")
        int reservedDelta,

        @Schema(description = "Reason for the movement")
        String reason,

        @Schema(description = "Movement creation timestamp")
        OffsetDateTime createdAt

) {
}