package com.davis.common.web;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(
        name = "ApiErrorResponse",
        description = "Standard API error response returned when an operation fails."
)
public record ApiErrorResponse(

        @Schema(
                description = "Timestamp when the error occurred.",
                example = "2026-12-15T18:30:00+03:00"
        )
        OffsetDateTime timestamp,

        @Schema(
                description = "HTTP status code.",
                example = "404"
        )
        int status,

        @Schema(
                description = "HTTP status description.",
                example = "Not Found"
        )
        String error,

        @Schema(
                description = "Human-readable explanation of the error.",
                example = "Product not found with ID: 550e8400-e29b-41d4-a716-446655440000"
        )
        String message,

        @Schema(
                description = "Field-level validation errors, when applicable."
        )
        Map<String, String> validationErrors

) {}

