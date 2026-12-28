package ru.chunkdeleter;

import net.minecraftforge.fml.common.Mod;
import ru.chunkdeleter.network.ChunkNetwork;

@Mod(ChunkDeleter.MOD_ID)
public class ChunkDeleter {
    public static final String MOD_ID = "chunkdeleter";

    public ChunkDeleter() {
        ChunkNetwork.register();
    }
}
