package com.davis.inventory.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Request to receive additional inventory stock")
public record StockReceiptRequest(

        @NotNull
        @Schema(
                description = "Unique identifier for this stock receipt operation",
                example = "550e8400-e29b-41d4-a716-446655440005"
        )
        UUID eventId,

        @NotNull
        @Schema(
                description = "Product identifier",
                example = "550e8400-e29b-41d4-a716-446655440003"
        )
        UUID productId,

        @Positive
        @Schema(
                description = "Quantity of stock received",
                example = "100"
        )
        int quantity,

        @Size(max = 500)
        @Schema(
                description = "Reason or reference for the stock receipt",
                example = "New supplier delivery"
        )
        String reason

) {
}