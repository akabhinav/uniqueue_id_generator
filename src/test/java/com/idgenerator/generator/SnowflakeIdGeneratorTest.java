package com.idgenerator.generator;

import com.idgenerator.exception.ClockMovedBackwardsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SnowflakeIdGenerator.
 */
class SnowflakeIdGeneratorTest {

    private SnowflakeIdGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new SnowflakeIdGenerator(1, 1);
    }

    @Test
    @DisplayName("Should generate unique IDs")
    void shouldGenerateUniqueIds() {
        Set<Long> ids = new HashSet<>();
        int count = 10000;

        for (int i = 0; i < count; i++) {
            long id = generator.nextId();
            assertTrue(ids.add(id), "Duplicate ID generated: " + id);
        }

        assertEquals(count, ids.size());
    }

    @Test
    @DisplayName("Should generate IDs in increasing order")
    void shouldGenerateIdsInIncreasingOrder() {
        long previousId = 0;

        for (int i = 0; i < 1000; i++) {
            long id = generator.nextId();
            assertTrue(id > previousId, "IDs should be in increasing order");
            previousId = id;
        }
    }

    @Test
    @DisplayName("Should generate positive IDs only")
    void shouldGeneratePositiveIds() {
        for (int i = 0; i < 1000; i++) {
            long id = generator.nextId();
            assertTrue(id > 0, "ID should be positive: " + id);
        }
    }

    @Test
    @DisplayName("Should fit IDs in 64 bits")
    void shouldFitIdsIn64Bits() {
        for (int i = 0; i < 1000; i++) {
            long id = generator.nextId();
            assertTrue(id >= 0 && id <= Long.MAX_VALUE, "ID should fit in 63 bits (positive long)");
        }
    }

    @Test
    @DisplayName("Should handle batch ID generation")
    void shouldHandleBatchIdGeneration() {
        int batchSize = 100;
        long[] ids = generator.nextIds(batchSize);

        assertEquals(batchSize, ids.length);

        Set<Long> idSet = new HashSet<>();
        for (long id : ids) {
            assertTrue(idSet.add(id), "Duplicate ID in batch: " + id);
        }
    }

    @Test
    @DisplayName("Should reject invalid batch size")
    void shouldRejectInvalidBatchSize() {
        assertThrows(IllegalArgumentException.class, () -> generator.nextIds(0));
        assertThrows(IllegalArgumentException.class, () -> generator.nextIds(-1));
        assertThrows(IllegalArgumentException.class, () -> generator.nextIds(10001));
    }

    @Test
    @DisplayName("Should parse ID correctly")
    void shouldParseIdCorrectly() {
        long id = generator.nextId();
        SnowflakeIdGenerator.SnowflakeIdInfo info = SnowflakeIdGenerator.parseId(id);

        assertEquals(id, info.id());
        assertEquals(1, info.datacenterId());
        assertEquals(1, info.machineId());
        assertTrue(info.timestamp() > 0);
        assertTrue(info.sequence() >= 0 && info.sequence() <= 4095);
    }

    @Test
    @DisplayName("Should reject invalid datacenter ID")
    void shouldRejectInvalidDatacenterId() {
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(32, 0));
    }

    @Test
    @DisplayName("Should reject invalid machine ID")
    void shouldRejectInvalidMachineId() {
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(0, -1));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(0, 32));
    }

    @Test
    @DisplayName("Should handle concurrent ID generation")
    void shouldHandleConcurrentIdGeneration() throws InterruptedException, ExecutionException {
        int threadCount = 10;
        int idsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Long> allIds = ConcurrentHashMap.newKeySet();

        CompletableFuture<?>[] futures = IntStream.range(0, threadCount)
            .mapToObj(i -> CompletableFuture.runAsync(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    long id = generator.nextId();
                    assertTrue(allIds.add(id), "Duplicate ID generated in concurrent test: " + id);
                }
            }, executor))
            .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).get();
        executor.shutdown();

        assertEquals(threadCount * idsPerThread, allIds.size());
    }

    @Test
    @DisplayName("Should get generator info")
    void shouldGetGeneratorInfo() {
        SnowflakeIdGenerator.GeneratorInfo info = generator.getInfo();

        assertEquals(1, info.datacenterId());
        assertEquals(1, info.machineId());
        assertEquals(4096, info.maxSequencePerMs());
        assertEquals(32, info.maxDatacenters());
        assertEquals(32, info.maxMachinesPerDatacenter());
    }

    @RepeatedTest(3)
    @DisplayName("Should generate IDs with different datacenter and machine IDs")
    void shouldGenerateIdsWithDifferentConfigurations() {
        SnowflakeIdGenerator gen1 = new SnowflakeIdGenerator(0, 0);
        SnowflakeIdGenerator gen2 = new SnowflakeIdGenerator(1, 1);
        SnowflakeIdGenerator gen3 = new SnowflakeIdGenerator(31, 31);

        long id1 = gen1.nextId();
        long id2 = gen2.nextId();
        long id3 = gen3.nextId();

        // All IDs should be different
        assertNotEquals(id1, id2);
        assertNotEquals(id2, id3);
        assertNotEquals(id1, id3);

        // Verify parsed datacenter and machine IDs
        assertEquals(0, SnowflakeIdGenerator.parseId(id1).datacenterId());
        assertEquals(0, SnowflakeIdGenerator.parseId(id1).machineId());
        assertEquals(1, SnowflakeIdGenerator.parseId(id2).datacenterId());
        assertEquals(1, SnowflakeIdGenerator.parseId(id2).machineId());
        assertEquals(31, SnowflakeIdGenerator.parseId(id3).datacenterId());
        assertEquals(31, SnowflakeIdGenerator.parseId(id3).machineId());
    }

    @Test
    @DisplayName("Should generate over 10000 IDs per second")
    void shouldGenerateOver10000IdsPerSecond() {
        int targetIdsPerSecond = 10000;
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < targetIdsPerSecond; i++) {
            generator.nextId();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Should complete in less than 1 second (1000ms)
        assertTrue(duration < 1000,
            String.format("Generated %d IDs in %dms, expected < 1000ms", targetIdsPerSecond, duration));
    }
}
