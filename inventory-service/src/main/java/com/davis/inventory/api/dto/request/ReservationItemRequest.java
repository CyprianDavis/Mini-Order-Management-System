package com.davis.inventory.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

@Schema(description = "Product and quantity to reserve")
public record ReservationItemRequest(

        @NotNull
        @Schema(
                description = "Product identifier from Product Catalog",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID productId,

        @Positive
        @Schema(
                description = "Quantity to reserve",
                example = "5"
        )
        int quantity

) {
}