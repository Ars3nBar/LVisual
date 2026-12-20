package ru.ars3nbar.visuals.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import ru.ars3nbar.visuals.audio.MusicPlayerEngine;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;

public class MusicPlayerModule extends VisualModule {

    public MusicPlayerModule() {
        super("Music Player HUD", "Неоновый мини-плеер снизу экрана с эквалайзером", Category.HUD_OVERLAY, true);
    }

    @Override
    public void onRender2D(GuiGraphics graphics, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        int sw = graphics.guiWidth();
        int sh = graphics.guiHeight();

        int boxW = 240;
        int boxH = 34;
        int x = (sw - boxW) / 2;
        int y = sh - 62; // Чуть выше хотбара

        int borderCol = LVisualClient.getAnimatedGradientColor(0.0f);

        // Полупрозрачный киберпанк-бокс с неоновой рамкой
        graphics.fill(x, y, x + boxW, y + boxH, 0xBB0A0A14);
        graphics.renderOutline(x, y, boxW, boxH, borderCol);

        // Анимированный эквалайзер слева
        long t = System.currentTimeMillis();
        for (int i = 0; i < 6; i++) {
            int barH = MusicPlayerEngine.isPlaying
                    ? (int) (6 + Math.abs(Math.sin(t / 130.0 + i * 0.9)) * 18)
                    : 4;
            int bx = x + 8 + i * 5;
            int by = y + boxH - 6 - barH;
            graphics.fill(bx, by, bx + 3, y + boxH - 6, borderCol);
        }

        // Название трека и статус
        String status = MusicPlayerEngine.isPlaying ? "▶ PLAYING" : "❚❚ PAUSED";
        graphics.drawString(mc.font, status, x + 44, y + 6, LVisualClient.secondaryNeon, true);

        String title = MusicPlayerEngine.currentTitle;
        if (mc.font.width(title) > boxW - 52) {
            title = mc.font.plainSubstrByWidth(title, boxW - 60) + "...";
        }
        graphics.drawString(mc.font, title, x + 44, y + 19, 0xFFF8F8F2, true);
    }
}
