package com.idgenerator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the Snowflake ID Generator service.
 *
 * This service provides a highly scalable distributed unique ID generation
 * system based on Twitter's Snowflake algorithm.
 *
 * Features:
 * - 64-bit unique IDs
 * - Time-ordered (sortable by creation time)
 * - Distributed generation without coordination
 * - High throughput (4096 IDs per millisecond per machine)
 */
@SpringBootApplication
public class SnowflakeIdGeneratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SnowflakeIdGeneratorApplication.class, args);
    }
}
