package com.idgenerator.dto;

import java.time.Instant;

/**
 * Response DTO for generator information.
 */
public record GeneratorInfoResponse(
    long datacenterId,
    long machineId,
    Instant epochTime,
    long maxSequencePerMs,
    long maxDatacenters,
    long maxMachinesPerDatacenter,
    long maxIdsPerSecond
) {}
