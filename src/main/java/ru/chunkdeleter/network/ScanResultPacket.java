package ru.chunkdeleter.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.chunkdeleter.client.ClientScanData;
import ru.chunkdeleter.world.RegionChunkScanner;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ScanResultPacket {
    private final List<RegionChunkScanner.ChunkCoordinate> chunks;
    private final boolean truncated;

    public ScanResultPacket(List<RegionChunkScanner.ChunkCoordinate> chunks, boolean truncated) {
        this.chunks = List.copyOf(chunks);
        this.truncated = truncated;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(truncated);
        buffer.writeVarInt(chunks.size());
        for (RegionChunkScanner.ChunkCoordinate chunk : chunks) {
            buffer.writeInt(chunk.x());
            buffer.writeInt(chunk.z());
        }
    }

    public static ScanResultPacket decode(FriendlyByteBuf buffer) {
        boolean truncated = buffer.readBoolean();
        int size = Math.min(buffer.readVarInt(), 100_000);
        List<RegionChunkScanner.ChunkCoordinate> chunks = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            chunks.add(new RegionChunkScanner.ChunkCoordinate(buffer.readInt(), buffer.readInt()));
        }
        return new ScanResultPacket(chunks, truncated);
    }

    public static void handle(ScanResultPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientScanData.set(packet.chunks, packet.truncated)));
        context.setPacketHandled(true);
    }
}
