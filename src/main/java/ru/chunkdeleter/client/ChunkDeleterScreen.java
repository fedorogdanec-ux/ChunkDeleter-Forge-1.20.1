package ru.chunkdeleter.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ChunkDeleterScreen extends Screen {
    public ChunkDeleterScreen() {
        super(Component.translatable("screen.chunkdeleter.title"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        graphics.drawCenteredString(this.font, this.title, centerX, centerY - 55, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.chunkdeleter.status"),
                centerX, centerY - 25, 0xFFD36A);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.chunkdeleter.description"),
                centerX, centerY + 5, 0xCCCCCC);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.chunkdeleter.close"),
                centerX, centerY + 45, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
