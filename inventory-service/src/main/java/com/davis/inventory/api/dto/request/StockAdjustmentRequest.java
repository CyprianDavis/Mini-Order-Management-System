package com.davis.inventory.api.dto.request;

import com.davis.inventory.api.validation.NotZero;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Request to adjust inventory stock")
public record StockAdjustmentRequest(

        @NotNull
        @Schema(
                description = "Unique identifier for this stock adjustment",
                example = "550e8400-e29b-41d4-a716-446655440006"
        )
        UUID eventId,

        @NotNull
        @Schema(
                description = "Product identifier",
                example = "550e8400-e29b-41d4-a716-446655440003"
        )
        UUID productId,

        @NotZero
        @Schema(
                description = "Signed quantity adjustment. Positive increases stock; negative decreases it.",
                example = "-3"
        )
        int quantityDelta,

        @Size(max = 500)
        @Schema(
                description = "Reason for the adjustment",
                example = "Correction after physical stock count"
        )
        String reason

) {
}