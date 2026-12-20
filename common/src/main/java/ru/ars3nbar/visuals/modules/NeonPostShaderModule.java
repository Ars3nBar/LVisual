package ru.ars3nbar.visuals.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;

public class NeonPostShaderModule extends VisualModule {

    public NeonPostShaderModule() {
        super("Neon Post-Shader", "Внутренняя неоновая виньетка, вспышка критов и пост-эффекты", Category.SHADERS, true);
    }

    @Override
    public void onRender2D(GuiGraphics graphics, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int sw = graphics.guiWidth();
        int sh = graphics.guiHeight();
        int neon = LVisualClient.getAnimatedGradientColor(1.0f);

        // Реактивная неоновая рамка-виньетка по периметру экрана (усиливается при получении урона)
        int hurt = mc.player.hurtTime;
        int alpha = hurt > 0 ? Math.min(140, hurt * 14) : 28;
        int col = hurt > 0 ? ((alpha << 24) | 0xFF5555) : ((alpha << 24) | (neon & 0x00FFFFFF));

        graphics.fillGradient(0, 0, sw, 18, col, 0x00000000);
        graphics.fillGradient(0, sh - 18, sw, sh, 0x00000000, col);
    }
}
