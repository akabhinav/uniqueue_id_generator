package com.idgenerator.generator;

import com.idgenerator.exception.ClockMovedBackwardsException;
import com.idgenerator.exception.InvalidSystemClockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Snowflake ID Generator implementation.
 *
 * Generates 64-bit unique IDs with the following structure:
 * - 1 bit: Sign bit (always 0)
 * - 41 bits: Timestamp (milliseconds since custom epoch)
 * - 5 bits: Datacenter ID (0-31)
 * - 5 bits: Machine ID (0-31)
 * - 12 bits: Sequence number (0-4095)
 *
 * This allows:
 * - 32 datacenters
 * - 32 machines per datacenter
 * - 4096 IDs per millisecond per machine
 * - ~69 years of operation from epoch
 */
public class SnowflakeIdGenerator {

    private static final Logger logger = LoggerFactory.getLogger(SnowflakeIdGenerator.class);

    // Bit lengths for each component
    private static final long SEQUENCE_BITS = 12L;
    private static final long MACHINE_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;

    // Maximum values
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS); // 4095
    private static final long MAX_MACHINE_ID = ~(-1L << MACHINE_ID_BITS); // 31
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS); // 31

    // Bit shifts
    private static final long MACHINE_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + MACHINE_ID_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + MACHINE_ID_BITS + DATACENTER_ID_BITS;

    // Custom epoch (November 4, 2010, 01:42:54 UTC - Twitter's epoch)
    private static final long CUSTOM_EPOCH = 1288834974657L;

    private final long datacenterId;
    private final long machineId;

    private long lastTimestamp = -1L;
    private long sequence = 0L;

    /**
     * Creates a new Snowflake ID generator.
     *
     * @param datacenterId Datacenter ID (0-31)
     * @param machineId Machine ID (0-31)
     * @throws IllegalArgumentException if IDs are out of valid range
     */
    public SnowflakeIdGenerator(long datacenterId, long machineId) {
        if (datacenterId < 0 || datacenterId > MAX_DATACENTER_ID) {
            throw new IllegalArgumentException(
                String.format("Datacenter ID must be between 0 and %d, got %d", MAX_DATACENTER_ID, datacenterId));
        }
        if (machineId < 0 || machineId > MAX_MACHINE_ID) {
            throw new IllegalArgumentException(
                String.format("Machine ID must be between 0 and %d, got %d", MAX_MACHINE_ID, machineId));
        }

        this.datacenterId = datacenterId;
        this.machineId = machineId;

        logger.info("Snowflake ID generator initialized with datacenterId={}, machineId={}",
                    datacenterId, machineId);
    }

    /**
     * Generates the next unique ID.
     *
     * This method is synchronized to ensure thread safety when multiple
     * threads request IDs simultaneously.
     *
     * @return A unique 64-bit ID
     * @throws ClockMovedBackwardsException if system clock moved backwards
     */
    public synchronized long nextId() {
        long currentTimestamp = getCurrentTimestamp();

        // Check for clock moving backwards
        if (currentTimestamp < lastTimestamp) {
            long offset = lastTimestamp - currentTimestamp;
            if (offset <= 5) {
                // For small offsets, wait it out
                try {
                    Thread.sleep(offset << 1);
                    currentTimestamp = getCurrentTimestamp();
                    if (currentTimestamp < lastTimestamp) {
                        throw new ClockMovedBackwardsException(
                            String.format("Clock moved backwards. Refusing to generate ID for %d milliseconds", offset));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new ClockMovedBackwardsException("Interrupted while waiting for clock to catch up");
                }
            } else {
                throw new ClockMovedBackwardsException(
                    String.format("Clock moved backwards. Refusing to generate ID for %d milliseconds", offset));
            }
        }

        // Same millisecond - increment sequence
        if (currentTimestamp == lastTimestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // Sequence overflow - wait for next millisecond
            if (sequence == 0) {
                currentTimestamp = waitForNextMillis(lastTimestamp);
            }
        } else {
            // New millisecond - reset sequence
            sequence = 0L;
        }

        lastTimestamp = currentTimestamp;

        // Generate ID
        return ((currentTimestamp - CUSTOM_EPOCH) << TIMESTAMP_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (machineId << MACHINE_ID_SHIFT)
                | sequence;
    }

    /**
     * Generates multiple IDs in a batch.
     *
     * @param count Number of IDs to generate
     * @return Array of unique IDs
     */
    public long[] nextIds(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }
        if (count > 10000) {
            throw new IllegalArgumentException("Maximum batch size is 10000");
        }

        long[] ids = new long[count];
        for (int i = 0; i < count; i++) {
            ids[i] = nextId();
        }
        return ids;
    }

    /**
     * Parses a Snowflake ID into its components.
     *
     * @param id The Snowflake ID to parse
     * @return SnowflakeIdInfo containing the parsed components
     */
    public static SnowflakeIdInfo parseId(long id) {
        long timestamp = (id >> TIMESTAMP_SHIFT) + CUSTOM_EPOCH;
        long datacenterId = (id >> DATACENTER_ID_SHIFT) & MAX_DATACENTER_ID;
        long machineId = (id >> MACHINE_ID_SHIFT) & MAX_MACHINE_ID;
        long sequence = id & MAX_SEQUENCE;

        return new SnowflakeIdInfo(id, timestamp, datacenterId, machineId, sequence);
    }

    /**
     * Gets the current timestamp in milliseconds.
     */
    private long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Waits for the next millisecond.
     */
    private long waitForNextMillis(long lastTimestamp) {
        long timestamp = getCurrentTimestamp();
        while (timestamp <= lastTimestamp) {
            timestamp = getCurrentTimestamp();
        }
        return timestamp;
    }

    /**
     * Returns information about this generator instance.
     */
    public GeneratorInfo getInfo() {
        return new GeneratorInfo(
            datacenterId,
            machineId,
            CUSTOM_EPOCH,
            MAX_SEQUENCE + 1,
            MAX_DATACENTER_ID + 1,
            MAX_MACHINE_ID + 1
        );
    }

    // Inner classes for returning parsed information

    public record SnowflakeIdInfo(
        long id,
        long timestamp,
        long datacenterId,
        long machineId,
        long sequence
    ) {}

    public record GeneratorInfo(
        long datacenterId,
        long machineId,
        long epoch,
        long maxSequencePerMs,
        long maxDatacenters,
        long maxMachinesPerDatacenter
    ) {}
}
