package ru.chunkdeleter.world;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Read-only Anvil region header scanner.
 *
 * It reads only the 8 KiB location/timestamp header and never writes to a
 * world. A non-zero location entry means that the corresponding chunk has
 * allocated sectors in the region file; it does not guarantee valid chunk NBT.
 */
public final class RegionChunkScanner {
    private static final int HEADER_BYTES = 8192;
    private static final int LOCATION_TABLE_BYTES = 4096;
    private static final int CHUNKS_PER_REGION = 32;
    private static final Pattern REGION_NAME = Pattern.compile("^r\\.(-?\\d+)\\.(-?\\d+)\\.mca$");

    private RegionChunkScanner() {
    }

    public record ChunkCoordinate(int x, int z) {
    }

    /**
     * Scans all region files in the supplied dimension's region directory.
     * Missing directories produce an empty result.
     */
    public static List<ChunkCoordinate> scan(Path regionDirectory) throws IOException {
        if (!Files.isDirectory(regionDirectory)) {
            return List.of();
        }

        List<Path> regionFiles = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(regionDirectory, "*.mca")) {
            for (Path file : stream) {
                if (REGION_NAME.matcher(file.getFileName().toString()).matches()) {
                    regionFiles.add(file);
                }
            }
        }
        regionFiles.sort(Comparator.comparing(path -> path.getFileName().toString()));

        List<ChunkCoordinate> chunks = new ArrayList<>();
        for (Path regionFile : regionFiles) {
            scanRegion(regionFile, chunks);
        }
        return List.copyOf(chunks);
    }

    private static void scanRegion(Path regionFile, List<ChunkCoordinate> output) throws IOException {
        Matcher matcher = REGION_NAME.matcher(regionFile.getFileName().toString());
        if (!matcher.matches()) {
            return;
        }

        int regionX;
        int regionZ;
        try {
            regionX = Integer.parseInt(matcher.group(1));
            regionZ = Integer.parseInt(matcher.group(2));
        } catch (NumberFormatException exception) {
            return;
        }

        try (FileChannel channel = FileChannel.open(regionFile, StandardOpenOption.READ)) {
            if (channel.size() < HEADER_BYTES) {
                return;
            }

            ByteBuffer locations = ByteBuffer.allocate(LOCATION_TABLE_BYTES)
                    .order(ByteOrder.BIG_ENDIAN);
            while (locations.hasRemaining()) {
                int read = channel.read(locations);
                if (read < 0) {
                    return;
                }
            }
            locations.flip();

            for (int localZ = 0; localZ < CHUNKS_PER_REGION; localZ++) {
                for (int localX = 0; localX < CHUNKS_PER_REGION; localX++) {
                    int index = localX + localZ * CHUNKS_PER_REGION;
                    int location = locations.getInt(index * Integer.BYTES);
                    int sectorOffset = location >>> 8;
                    int sectorCount = location & 0xFF;
                    if (sectorOffset > 0 && sectorCount > 0) {
                        output.add(new ChunkCoordinate(
                                regionX * CHUNKS_PER_REGION + localX,
                                regionZ * CHUNKS_PER_REGION + localZ
                        ));
                    }
                }
            }
        }
    }
}
