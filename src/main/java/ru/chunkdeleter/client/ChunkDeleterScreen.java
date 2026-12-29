package ru.chunkdeleter.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.chunkdeleter.network.ChunkNetwork;
import ru.chunkdeleter.world.RegionChunkScanner;

import java.util.HashSet;
import java.util.Set;

public class ChunkDeleterScreen extends Screen {
    private final Set<Long> selected = new HashSet<>();
    private double zoom = 8.0;
    private double panX;
    private double panZ;
    private double pressX;
    private double pressY;
    private double panStartX;
    private double panStartZ;
    private boolean dragging;

    public ChunkDeleterScreen() { super(Component.translatable("screen.chunkdeleter.title")); }

    @Override
    protected void init() {
        super.init();
        ClientScanData.reset();
        selected.clear();
        panX = 0;
        panZ = 0;
        if (minecraft != null && minecraft.player != null) ChunkNetwork.requestScan();
    }

    private int mapLeft() { return 18; }
    private int mapTop() { return 48; }
    private int mapRight() { return width - 18; }
    private int mapBottom() { return height - 42; }
    private boolean insideMap(double x, double y) {
        return x >= mapLeft() && x < mapRight() && y >= mapTop() && y < mapBottom();
    }

    private int playerChunkX() {
        return minecraft != null && minecraft.player != null ? (int) Math.floor(minecraft.player.getX() / 16.0) : 0;
    }
    private int playerChunkZ() {
        return minecraft != null && minecraft.player != null ? (int) Math.floor(minecraft.player.getZ() / 16.0) : 0;
    }

    private long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private int chunkAtX(double mouseX) {
        return (int) Math.floor(playerChunkX() + panX + (mouseX - width / 2.0) / zoom);
    }
    private int chunkAtZ(double mouseY) {
        return (int) Math.floor(playerChunkZ() + panZ + (mouseY - (mapTop() + mapBottom()) / 2.0) / zoom);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);

        int left = mapLeft(), top = mapTop(), right = mapRight(), bottom = mapBottom();
        graphics.fill(left, top, right, bottom, 0xCC101820);
        graphics.fill(left, top, right, top + 1, 0xFF687782);
        graphics.fill(left, bottom - 1, right, bottom, 0xFF687782);
        graphics.fill(left, top, left + 1, bottom, 0xFF687782);
        graphics.fill(right - 1, top, right, bottom, 0xFF687782);

        if (ClientScanData.hasReceived()) {
            double centerX = width / 2.0;
            double centerY = (top + bottom) / 2.0;
            int baseX = playerChunkX();
            int baseZ = playerChunkZ();
            for (RegionChunkScanner.ChunkCoordinate chunk : ClientScanData.getChunks()) {
                double sx = centerX + (chunk.x() - baseX - panX) * zoom;
                double sy = centerY + (chunk.z() - baseZ - panZ) * zoom;
                int x1 = (int) Math.floor(sx);
                int y1 = (int) Math.floor(sy);
                // GuiGraphics.fill uses an exclusive right/bottom edge. Keep each
                // chunk tile a fixed integer size so fractional pan offsets cannot
                // make neighbouring tiles overlap into stripes or solid blocks.
                int tileSize = Math.max(1, (int) Math.floor(zoom) - 1);
                int x2 = x1 + tileSize;
                int y2 = y1 + tileSize;
                if (x2 < left || x1 > right || y2 < top || y1 > bottom) continue;
                boolean isSelected = selected.contains(chunkKey(chunk.x(), chunk.z()));
                graphics.fill(Math.max(left + 1, x1), Math.max(top + 1, y1),
                        Math.min(right - 1, x2), Math.min(bottom - 1, y2),
                        isSelected ? 0xFFFFB347 : 0xFF65A9C8);
            }
        }

        // The player marker uses the same world-to-screen transform as chunks.
        // Panning moves the map and the player marker together.
        int playerX = (int) Math.round(width / 2.0 - panX * zoom);
        int playerY = (int) Math.round((top + bottom) / 2.0 - panZ * zoom);
        if (playerX >= left && playerX < right && playerY >= top && playerY < bottom) {
            graphics.fill(playerX - 2, playerY - 2, playerX + 3, playerY + 3, 0xFFFF5555);
        }

        Component status = ClientScanData.hasReceived()
                ? Component.translatable("screen.chunkdeleter.result", ClientScanData.count())
                : Component.translatable("screen.chunkdeleter.scanning");
        graphics.drawString(font, status, left + 5, 28, 0xFFD36A, false);
        graphics.drawString(font, Component.translatable("screen.chunkdeleter.selected", selected.size()),
                left + 5, bottom + 7, 0xFFFFC56B, false);
        graphics.drawString(font, Component.translatable("screen.chunkdeleter.map_help"),
                width / 2, bottom + 7, 0xFFCCCCCC, false);
        if (ClientScanData.isTruncated()) {
            graphics.drawString(font, Component.translatable("screen.chunkdeleter.warning"),
                    right - 5 - font.width(Component.translatable("screen.chunkdeleter.warning")),
                    28, 0xFFFF7777, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && insideMap(mouseX, mouseY)) {
            pressX = mouseX;
            pressY = mouseY;
            panStartX = panX;
            panStartZ = panZ;
            dragging = false;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && insideMap(pressX, pressY)) {
            if (Math.abs(mouseX - pressX) + Math.abs(mouseY - pressY) > 3) dragging = true;
            if (dragging) {
                // Calculate from the original press position. This avoids accumulating
                // inconsistent drag deltas and keeps the map grid stable while panning.
                panX = panStartX - (mouseX - pressX) / zoom;
                panZ = panStartZ - (mouseY - pressY) / zoom;
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && insideMap(pressX, pressY)) {
            if (!dragging && insideMap(mouseX, mouseY) && ClientScanData.hasReceived()) {
                int chunkX = chunkAtX(mouseX);
                int chunkZ = chunkAtZ(mouseY);
                boolean exists = ClientScanData.getChunks().stream()
                        .anyMatch(chunk -> chunk.x() == chunkX && chunk.z() == chunkZ);
                if (exists) {
                    long key = chunkKey(chunkX, chunkZ);
                    if (!selected.add(key)) selected.remove(key);
                }
            }
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (insideMap(mouseX, mouseY)) {
            zoom = Math.max(2.0, Math.min(20.0, zoom + delta));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
