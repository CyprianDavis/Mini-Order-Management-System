package com.davis.catalog.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateProductRequest(

        @NotBlank
        @Size(max = 64)
        String sku,

        @NotBlank
        @Size(max = 60)
        String name,
        @NotBlank
        @Size(max = 100 )
        String description,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal unitPrice,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency

) {}
