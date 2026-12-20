package ru.ars3nbar.visuals.core;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;

public abstract class VisualModule {
    public final String name;
    public final String description;
    public final Category category;
    public boolean enabled;

    public enum Category {
        WORLD_3D("3D Мир"),
        HUD_OVERLAY("HUD & Плеер"),
        COSMETICS("3D Косметика"),
        SHADERS("GLSL Шейдеры");

        public final String title;
        Category(String title) { this.title = title; }
    }

    public VisualModule(String name, String description, Category category, boolean defaultEnabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
        if (this.enabled) onEnable();
        else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onRender2D(GuiGraphics graphics, float partialTicks) {}
    public void onRender3D(PoseStack poseStack, float partialTicks) {}
}
