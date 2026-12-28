package ru.chunkdeleter.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.network.NetworkEvent;
import ru.chunkdeleter.world.RegionChunkScanner;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;

public class ScanRequestPacket {
    public ScanRequestPacket() {}

    public static void encode(ScanRequestPacket packet, FriendlyByteBuf buffer) {}

    public static ScanRequestPacket decode(FriendlyByteBuf buffer) {
        return new ScanRequestPacket();
    }

    public static void handle(ScanRequestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer player = context.getSender();
        context.enqueueWork(() -> {
            if (player == null) return;
            ServerLevel level = player.serverLevel();
            Path worldRoot = player.server.getWorldPath(LevelResource.ROOT);
            Path dimensionRoot;
            if (level.dimension() == Level.NETHER) {
                dimensionRoot = worldRoot.resolve("DIM-1");
            } else if (level.dimension() == Level.END) {
                dimensionRoot = worldRoot.resolve("DIM1");
            } else {
                dimensionRoot = worldRoot;
            }

            try {
                List<RegionChunkScanner.ChunkCoordinate> found =
                        RegionChunkScanner.scan(dimensionRoot.resolve("region"));
                // Keep the response bounded so a very large world cannot create an oversized packet.
                int limit = Math.min(found.size(), 100_000);
                ChunkNetwork.sendResult(player, new ScanResultPacket(found.subList(0, limit), found.size() > limit));
            } catch (Exception exception) {
                ChunkNetwork.sendResult(player, new ScanResultPacket(List.of(), true));
            }
        });
        context.setPacketHandled(true);
    }
}
