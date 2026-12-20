package ru.ars3nbar.visuals.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.ars3nbar.visuals.audio.MusicPlayerEngine;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;

public class LVisualClickGui extends Screen {
    private VisualModule.Category selectedCategory = VisualModule.Category.WORLD_3D;
    private EditBox urlInput;

    public LVisualClickGui() {
        super(Component.literal("LVisual ClickGUI"));
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int panelW = 520;
        int panelH = 340;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;

        // Вкладки категорий слева
        int tabY = y + 42;
        for (VisualModule.Category cat : VisualModule.Category.values()) {
            final VisualModule.Category currentCat = cat;
            this.addRenderableWidget(Button.builder(Component.literal(cat.title), btn -> {
                this.selectedCategory = currentCat;
                this.init();
            }).bounds(x + 12, tabY, 115, 24).build());
            tabY += 30;
        }

        // Переключатели неоновых тем слева внизу
        this.addRenderableWidget(Button.builder(Component.literal("Тема: Кибер-Розовый"), btn -> {
            LVisualClient.primaryNeon = 0xFFFF79C6;
            LVisualClient.secondaryNeon = 0xFF8BE9FD;
        }).bounds(x + 12, y + panelH - 96, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Тема: Токсик-Лайм"), btn -> {
            LVisualClient.primaryNeon = 0xFF50FA7B;
            LVisualClient.secondaryNeon = 0xFF8BE9FD;
        }).bounds(x + 12, y + panelH - 72, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Тема: Аметист-Неон"), btn -> {
            LVisualClient.primaryNeon = 0xFFBD93F9;
            LVisualClient.secondaryNeon = 0xFFFFB86C;
        }).bounds(x + 12, y + panelH - 48, 115, 20).build());

        // Список модулей выбранной категории
        int modY = y + 42;
        for (VisualModule mod : LVisualClient.MODULES) {
            if (mod.category != selectedCategory) continue;
            final VisualModule m = mod;
            String label = (m.enabled ? "✔ " : "✖ ") + m.name;
            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                m.toggle();
                btn.setMessage(Component.literal((m.enabled ? "✔ " : "✖ ") + m.name));
            }).bounds(x + 142, modY, 362, 26).build());
            modY += 32;
        }

        // Блок управления аудиоплеером в нижней части меню
        int audioY = y + panelH - 68;
        this.addRenderableWidget(Button.builder(Component.literal("⏮"), btn -> MusicPlayerEngine.prevTrack())
                .bounds(x + 142, audioY, 28, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("⏯"), btn -> MusicPlayerEngine.togglePlayPause())
                .bounds(x + 174, audioY, 28, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("⏭"), btn -> MusicPlayerEngine.nextTrack())
                .bounds(x + 206, audioY, 28, 20).build());

        this.urlInput = new EditBox(this.font, x + 142, audioY + 26, 275, 20, Component.literal("URL трека (.wav)"));
        this.urlInput.setMaxLength(512);
        this.urlInput.setHint(Component.literal("Вставь прямую ссылку на .wav трек..."));
        this.addRenderableWidget(this.urlInput);

        this.addRenderableWidget(Button.builder(Component.literal("Загрузить"), btn -> {
            MusicPlayerEngine.downloadFromUrl(this.urlInput.getValue());
            this.urlInput.setValue("");
        }).bounds(x + 422, audioY + 26, 82, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // Затемнение фона с неоновой дымкой
        graphics.fill(0, 0, this.width, this.height, 0x9906060E);

        int panelW = 520;
        int panelH = 340;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;
        int borderCol = LVisualClient.getAnimatedGradientColor(0.0f);

        // Главная панель ClickGUI
        graphics.fill(x, y, x + panelW, y + panelH, 0xEE0B0B16);
        graphics.renderOutline(x, y, panelW, panelH, borderCol);

        // Разделительная линия между вкладками и модулями
        graphics.fill(x + 134, y + 34, x + 135, y + panelH - 10, 0x55BD93F9);

        // Шапка окна
        graphics.drawString(this.font, "✦ LVISUAL // NEURAL VISUAL ENGINE v" + LVisualClient.VERSION, x + 14, y + 12, borderCol, true);
        graphics.drawString(this.font, "Категория: " + selectedCategory.title, x + 142, y + 26, 0xFF8BE9FD, true);

        // Статус текущего трека над контролами плеера
        String trackInfo = "♪ Трек: " + MusicPlayerEngine.currentTitle;
        if (this.font.width(trackInfo) > 260) {
            trackInfo = this.font.plainSubstrByWidth(trackInfo, 255) + "...";
        }
        graphics.drawString(this.font, trackInfo, x + 242, y + panelH - 62, 0xFFF8F8F2, true);

        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

