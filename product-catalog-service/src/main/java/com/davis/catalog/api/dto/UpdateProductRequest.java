
package com.davis.catalog.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(
        name = "UpdateProductRequest",
        description = "Request payload for updating an existing product in the product catalog."
)
public record UpdateProductRequest(

        @Schema(
                description = "Updated product name.",
                example = "Dell Latitude 5420",
                maxLength = 200
        )
        @Size(max = 200)
        String name,

        @Schema(
                description = "Updated unique product stock keeping unit (SKU).",
                example = "LAPTOP-DELL-001",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        String sku,

        @Schema(
                description = "Updated product description.",
                example = "Dell Latitude laptop with Intel Core i5 processor and 16GB RAM."
        )
        String description,

        @Schema(
                description = "Updated product unit price. Must be zero or greater and have at most two decimal places.",
                example = "1250000.00",
                minimum = "0.00",
                maximum = "99999999999999999.99",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal unitPrice,

        @Schema(
                description = "Three-letter ISO 4217 currency code in uppercase.",
                example = "UGX",
                pattern = "^[A-Z]{3}$",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = 3,
                maxLength = 3
        )
        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Schema(
                description = "Indicates whether the product is active and available for use.",
                example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull
        Boolean active

) {}
