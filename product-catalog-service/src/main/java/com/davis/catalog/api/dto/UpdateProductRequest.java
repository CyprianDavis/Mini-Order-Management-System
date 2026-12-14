package com.davis.catalog.api.dto;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateProductRequest(


        @Size(max = 200)
        String name,

        @NotBlank
        String sku,

        String description,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal unitPrice,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @NotNull
        Boolean active

) {}
