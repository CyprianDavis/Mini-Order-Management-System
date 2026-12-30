package com.davis.inventory.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@Schema(description = "Request to reserve inventory for an order")
public record CreateReservationRequest(


        @NotNull
        @Schema(
                description = "Identifier of the order associated with this reservation",
                example = "550e8400-e29b-41d4-a716-446655440002"
        )
        UUID orderId,

        @NotEmpty
        @Valid
        @Schema(description = "Products and quantities to reserve")
        List<ReservationItemRequest> items

) {
}