
package com.davis.catalog.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(
        name = "CreateProductRequest",
        description = "Request payload for creating a new product in the product catalog."
)
public record CreateProductRequest(

        @Schema(
                description = "Unique product stock keeping unit (SKU).",
                example = "LAPTOP-DELL-001",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 64
        )
        @NotBlank
        @Size(max = 64)
        String sku,

        @Schema(
                description = "Product name.",
                example = "Dell Latitude 5420",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 60
        )
        @NotBlank
        @Size(max = 60)
        String name,

        @Schema(
                description = "Detailed description of the product.",
                example = "Dell Latitude laptop with Intel Core i5 processor and 16GB RAM.",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 100
        )
        @NotBlank
        @Size(max = 100)
        String description,

        @Schema(
                description = "Product unit price. Must be zero or greater and have at most two decimal places.",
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
        String currency

) {}
