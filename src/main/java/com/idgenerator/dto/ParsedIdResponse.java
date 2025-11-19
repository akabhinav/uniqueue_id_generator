package com.idgenerator.dto;

import java.time.Instant;

/**
 * Response DTO for parsed Snowflake ID information.
 */
public record ParsedIdResponse(
    long id,
    String idString,
    Instant timestamp,
    long datacenterId,
    long machineId,
    long sequence
) {}
