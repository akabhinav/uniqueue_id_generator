package com.idgenerator.service;

import com.idgenerator.dto.*;
import com.idgenerator.generator.SnowflakeIdGenerator;
import com.idgenerator.generator.SnowflakeIdGenerator.GeneratorInfo;
import com.idgenerator.generator.SnowflakeIdGenerator.SnowflakeIdInfo;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Service layer for ID generation operations.
 */
@Service
public class IdGeneratorService {

    private final SnowflakeIdGenerator generator;

    public IdGeneratorService(SnowflakeIdGenerator generator) {
        this.generator = generator;
    }

    /**
     * Generates a single unique ID.
     */
    public IdResponse generateId() {
        long id = generator.nextId();
        return new IdResponse(id);
    }

    /**
     * Generates multiple unique IDs in a batch.
     */
    public BatchIdResponse generateIds(int count) {
        long[] ids = generator.nextIds(count);
        return new BatchIdResponse(ids);
    }

    /**
     * Parses a Snowflake ID and returns its components.
     */
    public ParsedIdResponse parseId(long id) {
        SnowflakeIdInfo info = SnowflakeIdGenerator.parseId(id);
        return new ParsedIdResponse(
            info.id(),
            String.valueOf(info.id()),
            Instant.ofEpochMilli(info.timestamp()),
            info.datacenterId(),
            info.machineId(),
            info.sequence()
        );
    }

    /**
     * Returns information about the generator configuration.
     */
    public GeneratorInfoResponse getGeneratorInfo() {
        GeneratorInfo info = generator.getInfo();
        return new GeneratorInfoResponse(
            info.datacenterId(),
            info.machineId(),
            Instant.ofEpochMilli(info.epoch()),
            info.maxSequencePerMs(),
            info.maxDatacenters(),
            info.maxMachinesPerDatacenter(),
            info.maxSequencePerMs() * 1000 // Max IDs per second
        );
    }
}
