package ru.chunkdeleter.client;

import ru.chunkdeleter.world.RegionChunkScanner;
import java.util.List;

public final class ClientScanData {
    private static volatile List<RegionChunkScanner.ChunkCoordinate> chunks = List.of();
    private static volatile boolean truncated;
    private static volatile boolean received;

    private ClientScanData() {}

    public static void set(List<RegionChunkScanner.ChunkCoordinate> result, boolean wasTruncated) {
        chunks = List.copyOf(result);
        truncated = wasTruncated;
        received = true;
    }

    public static List<RegionChunkScanner.ChunkCoordinate> getChunks() { return chunks; }
    public static int count() { return chunks.size(); }
    public static boolean isTruncated() { return truncated; }
    public static boolean hasReceived() { return received; }

    public static void reset() {
        chunks = List.of();
        truncated = false;
        received = false;
    }
}
