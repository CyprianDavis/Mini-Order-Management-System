package com.davis.catalog.api.dto;


import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductResponse(

        UUID id,
        String sku,
        String name,
        String description,
        BigDecimal unitPrice,
        String currency,
        boolean active,
        Long version,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {}
