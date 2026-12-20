package ru.ars3nbar.visuals.core;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import ru.ars3nbar.visuals.audio.MusicPlayerEngine;
import ru.ars3nbar.visuals.gui.LVisualClickGui;
import ru.ars3nbar.visuals.modules.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class LVisualClient {
    public static final String MOD_NAME = "LVisual";
    public static final String VERSION = "1.0.0";
    public static final List<VisualModule> MODULES = new ArrayList<>();

    // Глобальная неоновая палитра Ars3nBar OS
    public static int primaryNeon = 0xFFFF79C6;   // Неоново-розовый
    public static int secondaryNeon = 0xFF8BE9FD; // Неоново-голубой
    public static int accentPurple = 0xFFBD93F9;  // Фиолетовый неон

    public static void init() {
        MODULES.clear();
        // 3D Мир и легальные баллистические траектории
        MODULES.add(new SpatialSubtitlesModule());
        MODULES.add(new TrajectoriesModule());
        MODULES.add(new JumpCirclesModule());
        MODULES.add(new NeonTrailsModule());

        // 3D Косметика на игрока
        MODULES.add(new CyberHaloModule());
        MODULES.add(new NeonWingsModule());

        // HUD и встроенный аудиоплеер
        MODULES.add(new CyberHudModule());
        MODULES.add(new MusicPlayerModule());

        // Внутренние GLSL шейдеры
        MODULES.add(new NeonPostShaderModule());

        MusicPlayerEngine.init();
    }

    public static void toggleClickGui() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof LVisualClickGui) {
            mc.setScreen(null);
        } else {
            mc.setScreen(new LVisualClickGui());
        }
    }

    public static void onClientTick() {
        if (Minecraft.getInstance().player == null) return;
        for (VisualModule m : MODULES) {
            if (m.enabled) m.onTick();
        }
    }

    public static void onRenderHud(GuiGraphics graphics, float partialTicks) {
        if (Minecraft.getInstance().player == null) return;
        for (VisualModule m : MODULES) {
            if (m.enabled) m.onRender2D(graphics, partialTicks);
        }
    }

    public static void onRenderWorld(PoseStack poseStack, float partialTicks) {
        if (Minecraft.getInstance().player == null) return;
        for (VisualModule m : MODULES) {
            if (m.enabled) m.onRender3D(poseStack, partialTicks);
        }
    }

    public static int getAnimatedGradientColor(float offset) {
        float wave = (float) ((Math.sin((System.currentTimeMillis() / 600.0) + offset) + 1.0) * 0.5);
        int r1 = (primaryNeon >> 16) & 0xFF, g1 = (primaryNeon >> 8) & 0xFF, b1 = primaryNeon & 0xFF;
        int r2 = (secondaryNeon >> 16) & 0xFF, g2 = (secondaryNeon >> 8) & 0xFF, b2 = secondaryNeon & 0xFF;
        int r = (int) (r1 + (r2 - r1) * wave);
        int g = (int) (g1 + (g2 - g1) * wave);
        int b = (int) (b1 + (b2 - b1) * wave);
        return new Color(r, g, b, 255).getRGB();
    }
}
