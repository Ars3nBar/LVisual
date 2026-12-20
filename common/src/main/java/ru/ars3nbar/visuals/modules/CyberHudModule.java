package ru.ars3nbar.visuals.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;

public class CyberHudModule extends VisualModule {

    public CyberHudModule() {
        super("Cyber HUD", "Неоновый Watermark, FPS/Coords и визуализатор клавиш WASD", Category.HUD_OVERLAY, true);
    }

    @Override
    public void onRender2D(GuiGraphics graphics, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int borderCol = LVisualClient.getAnimatedGradientColor(0.0f);
        String info = String.format("✦ LVISUAL // %d FPS // XYZ: %d %d %d",
                mc.getFps(),
                (int) mc.player.getX(),
                (int) mc.player.getY(),
                (int) mc.player.getZ());

        int w = mc.font.width(info) + 16;
        graphics.fill(8, 8, 8 + w, 24, 0xCC0A0A14);
        graphics.renderOutline(8, 8, w, 16, borderCol);
        graphics.drawString(mc.font, info, 15, 12, 0xFFF8F8F2, true);

        // Keystrokes (W A S D)
        int kx = 28, ky = 34;
        drawKey(graphics, mc, "W", kx, ky, mc.options.keyUp.isDown(), borderCol);
        drawKey(graphics, mc, "A", kx - 20, ky + 20, mc.options.keyLeft.isDown(), borderCol);
        drawKey(graphics, mc, "S", kx, ky + 20, mc.options.keyDown.isDown(), borderCol);
        drawKey(graphics, mc, "D", kx + 20, ky + 20, mc.options.keyRight.isDown(), borderCol);
    }

    private void drawKey(GuiGraphics g, Minecraft mc, String label, int x, int y, boolean pressed, int neon) {
        int bg = pressed ? (0xAA000000 | (neon & 0x00FFFFFF)) : 0xAA0A0A14;
        g.fill(x, y, x + 18, y + 18, bg);
        g.renderOutline(x, y, 18, 18, pressed ? 0xFFFFFFFF : neon);
        g.drawCenteredString(mc.font, label, x + 9, y + 5, pressed ? 0xFF080812 : 0xFFF8F8F2);
    }
}
