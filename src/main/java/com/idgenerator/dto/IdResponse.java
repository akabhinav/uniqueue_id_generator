package com.idgenerator.dto;

import java.time.Instant;

/**
 * Response DTO for a single generated ID.
 */
public record IdResponse(
    long id,
    String idString,
    Instant generatedAt
) {
    public IdResponse(long id) {
        this(id, String.valueOf(id), Instant.now());
    }
}
