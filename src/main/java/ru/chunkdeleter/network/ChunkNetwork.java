package ru.chunkdeleter.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.chunkdeleter.ChunkDeleter;

public final class ChunkNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChunkDeleter.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );

    private static int packetId;

    private ChunkNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(ScanRequestPacket.class, packetId++)
                .encoder(ScanRequestPacket::encode)
                .decoder(ScanRequestPacket::decode)
                .consumerMainThread(ScanRequestPacket::handle)
                .add();
        CHANNEL.messageBuilder(ScanResultPacket.class, packetId++)
                .encoder(ScanResultPacket::encode)
                .decoder(ScanResultPacket::decode)
                .consumerMainThread(ScanResultPacket::handle)
                .add();
    }

    public static void requestScan() {
        CHANNEL.sendToServer(new ScanRequestPacket());
    }

    public static void sendResult(ServerPlayer player, ScanResultPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
