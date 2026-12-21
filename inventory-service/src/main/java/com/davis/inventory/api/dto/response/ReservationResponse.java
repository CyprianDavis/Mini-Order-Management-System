package com.davis.inventory.api.dto.response;

import com.davis.inventory.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Represents the result and current state of an inventory reservation.
 *
 * @param reservationId unique identifier of the reservation
 * @param orderId       identifier of the associated order
 * @param status        current reservation lifecycle status
 * @param failureReason explanation when the reservation is rejected
 * @param expiresAt     reservation expiry timestamp
 * @param version       entity version used for optimistic locking
 * @param items         products and quantities included in the reservation
 * @param createdAt     timestamp when the reservation was created
 * @param updatedAt     timestamp when the reservation was last updated
 */
@Schema(description = "Inventory reservation details")
public record ReservationResponse(

        @Schema(description = "Reservation identifier")
        UUID reservationId,

        @Schema(description = "Associated order identifier")
        UUID orderId,

        @Schema(description = "Current reservation status")
        ReservationStatus status,

        @Schema(description = "Reason for rejection, if applicable")
        String failureReason,

        @Schema(description = "Reservation expiry timestamp")
        OffsetDateTime expiresAt,

        @Schema(description = "Optimistic locking version")
        Long version,

        @Schema(description = "Reserved products")
        List<ReservationItemResponse> items,

        @Schema(description = "Reservation creation timestamp")
        OffsetDateTime createdAt,

        @Schema(description = "Last reservation update timestamp")
        OffsetDateTime updatedAt

) {
}