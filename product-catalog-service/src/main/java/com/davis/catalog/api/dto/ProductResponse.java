
package com.davis.catalog.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
@Builder
@Schema(
        name = "ProductResponse",
        description = "Response containing product details returned by the product catalog API."
)
public record ProductResponse(

        @Schema(
                description = "Unique identifier of the product.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Unique product stock keeping unit (SKU).",
                example = "LAPTOP-DELL-001"
        )
        String sku,

        @Schema(
                description = "Product name.",
                example = "Dell Latitude 5420"
        )
        String name,

        @Schema(
                description = "Detailed description of the product.",
                example = "Dell Latitude laptop with Intel Core i5 processor and 16GB RAM."
        )
        String description,

        @Schema(
                description = "Product unit price.",
                example = "1250000.00"
        )
        BigDecimal unitPrice,

        @Schema(
                description = "Three-letter ISO 4217 currency code.",
                example = "UGX"
        )
        String currency,

        @Schema(
                description = "Indicates whether the product is active.",
                example = "true"
        )
        boolean active,

        @Schema(
                description = "Version number used for optimistic locking.",
                example = "1"
        )
        Long version,

        @Schema(
                description = "Timestamp indicating when the product was created.",
                example = "2026-12-15T10:30:00+03:00"
        )
        OffsetDateTime createdAt,

        @Schema(
                description = "Timestamp indicating when the product was last updated.",
                example = "2026-12-15T11:45:00+03:00"
        )
        OffsetDateTime updatedAt

) {}
