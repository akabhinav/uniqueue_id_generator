package com.idgenerator.dto;

import java.time.Instant;

/**
 * Standard error response DTO.
 */
public record ErrorResponse(
    int status,
    String errorCode,
    String message,
    Instant timestamp
) {}
