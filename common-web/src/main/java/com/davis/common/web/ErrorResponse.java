package com.davis.common.web;

import java.time.Instant;
import java.util.Map;

/** Standard error envelope (SDD 12.4). */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        String path,
        String traceId,
        Map<String, Object> details) {
}
