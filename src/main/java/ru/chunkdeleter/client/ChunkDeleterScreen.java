package ru.chunkdeleter.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.chunkdeleter.network.ChunkNetwork;

public class ChunkDeleterScreen extends Screen {
    public ChunkDeleterScreen() { super(Component.translatable("screen.chunkdeleter.title")); }

    @Override
    protected void init() {
        super.init();
        ClientScanData.reset();
        if (minecraft != null && minecraft.player != null) ChunkNetwork.requestScan();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int centerX = width / 2;
        int centerY = height / 2;
        graphics.drawCenteredString(font, title, centerX, centerY - 65, 0xFFFFFF);
        Component status = ClientScanData.hasReceived()
                ? Component.translatable("screen.chunkdeleter.result", ClientScanData.count())
                : Component.translatable("screen.chunkdeleter.scanning");
        graphics.drawCenteredString(font, status, centerX, centerY - 30, 0xFFD36A);
        if (ClientScanData.isTruncated()) {
            graphics.drawCenteredString(font, Component.translatable("screen.chunkdeleter.warning"),
                    centerX, centerY - 5, 0xFF7777);
        }
        graphics.drawCenteredString(font, Component.translatable("screen.chunkdeleter.description"),
                centerX, centerY + 25, 0xCCCCCC);
        graphics.drawCenteredString(font, Component.translatable("screen.chunkdeleter.close"),
                centerX, centerY + 55, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
