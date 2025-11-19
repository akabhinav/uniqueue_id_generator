package com.idgenerator.controller;

import com.idgenerator.dto.*;
import com.idgenerator.service.IdGeneratorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for ID generation endpoints.
 */
@RestController
@RequestMapping("/api/v1/ids")
public class IdGeneratorController {

    private static final Logger logger = LoggerFactory.getLogger(IdGeneratorController.class);

    private final IdGeneratorService idGeneratorService;

    public IdGeneratorController(IdGeneratorService idGeneratorService) {
        this.idGeneratorService = idGeneratorService;
    }

    /**
     * Generates a single unique ID.
     *
     * GET /api/v1/ids
     */
    @GetMapping
    public ResponseEntity<IdResponse> generateId() {
        logger.debug("Generating single ID");
        IdResponse response = idGeneratorService.generateId();
        return ResponseEntity.ok(response);
    }

    /**
     * Generates multiple unique IDs in a batch.
     *
     * GET /api/v1/ids/batch?count=100
     *
     * @param count Number of IDs to generate (1-10000)
     */
    @GetMapping("/batch")
    public ResponseEntity<BatchIdResponse> generateBatchIds(
            @RequestParam(defaultValue = "10") int count) {
        logger.debug("Generating batch of {} IDs", count);
        BatchIdResponse response = idGeneratorService.generateIds(count);
        return ResponseEntity.ok(response);
    }

    /**
     * Parses a Snowflake ID and returns its components.
     *
     * GET /api/v1/ids/{id}/parse
     *
     * @param id The Snowflake ID to parse
     */
    @GetMapping("/{id}/parse")
    public ResponseEntity<ParsedIdResponse> parseId(@PathVariable long id) {
        logger.debug("Parsing ID: {}", id);
        ParsedIdResponse response = idGeneratorService.parseId(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Returns information about the generator configuration.
     *
     * GET /api/v1/ids/info
     */
    @GetMapping("/info")
    public ResponseEntity<GeneratorInfoResponse> getGeneratorInfo() {
        logger.debug("Getting generator info");
        GeneratorInfoResponse response = idGeneratorService.getGeneratorInfo();
        return ResponseEntity.ok(response);
    }
}
