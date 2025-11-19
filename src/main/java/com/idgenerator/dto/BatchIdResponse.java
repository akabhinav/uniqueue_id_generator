package com.idgenerator.dto;

import java.time.Instant;
import java.util.List;

/**
 * Response DTO for batch ID generation.
 */
public record BatchIdResponse(
    List<Long> ids,
    List<String> idStrings,
    int count,
    Instant generatedAt
) {
    public BatchIdResponse(long[] ids) {
        this(
            toLongList(ids),
            toStringList(ids),
            ids.length,
            Instant.now()
        );
    }

    private static List<Long> toLongList(long[] ids) {
        return java.util.Arrays.stream(ids).boxed().toList();
    }

    private static List<String> toStringList(long[] ids) {
        return java.util.Arrays.stream(ids)
            .mapToObj(String::valueOf)
            .toList();
    }
}
