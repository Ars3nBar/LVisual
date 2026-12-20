package ru.ars3nbar.visuals.gui;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import ru.ars3nbar.visuals.core.LVisualClient;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

public class LVisualTitleScreen extends Screen {
    private EditBox nickInput;
    private String statusMsg = "";
    private final float[][] particles = new float[45][4];

    public LVisualTitleScreen() {
        super(Component.literal("LVisual Main Menu"));
        Random r = new Random();
        for (int i = 0; i < particles.length; i++) {
            particles[i][0] = r.nextFloat(); // x
            particles[i][1] = r.nextFloat(); // y
            particles[i][2] = 0.0005f + r.nextFloat() * 0.0015f; // speed
            particles[i][3] = 1.5f + r.nextFloat() * 2.5f; // size
        }
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Главные кнопки по центру
        this.addRenderableWidget(Button.builder(Component.literal("✦ Одиночная игра"), btn ->
                Minecraft.getInstance().setScreen(new SelectWorldScreen(this))
        ).bounds(cx - 105, cy - 35, 210, 24).build());

        this.addRenderableWidget(Button.builder(Component.literal("⚡ Сетевая игра"), btn ->
                Minecraft.getInstance().setScreen(new JoinMultiplayerScreen(this))
        ).bounds(cx - 105, cy - 5, 210, 24).build());

        this.addRenderableWidget(Button.builder(Component.literal("◈ Настройки визуалов (LVisual)"), btn ->
                Minecraft.getInstance().setScreen(new LVisualClickGui())
        ).bounds(cx - 105, cy + 25, 210, 24).build());

        this.addRenderableWidget(Button.builder(Component.literal("⚙ Настройки игры"), btn ->
                Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options))
        ).bounds(cx - 105, cy + 55, 102, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("✕ Выход"), btn ->
                Minecraft.getInstance().stop()
        ).bounds(cx + 3, cy + 55, 102, 22).build());

        // Встроенная панель смены ника в левом верхнем углу
        this.nickInput = new EditBox(this.font, 16, 36, 150, 20, Component.literal("Никнейм"));
        this.nickInput.setMaxLength(16);
        this.nickInput.setValue(Minecraft.getInstance().getUser().getName());
        this.addRenderableWidget(this.nickInput);

        this.addRenderableWidget(Button.builder(Component.literal("Сменить ник"), btn -> applyNewNickname(this.nickInput.getValue()))
                .bounds(16, 60, 150, 20).build());
    }

    private void applyNewNickname(String rawName) {
        String clean = rawName.trim();
        if (clean.length() < 3 || clean.length() > 16) {
            statusMsg = "Ник должен быть от 3 до 16 символов";
            return;
        }
        try {
            UUID offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + clean).getBytes(StandardCharsets.UTF_8));
            User newUser = new User(clean, offlineUuid, "0", Optional.empty(), Optional.empty(), User.Type.LEGACY);
            // Подменяем поле user в Minecraft клиенте через рефлексию
            for (var field : Minecraft.class.getDeclaredFields()) {
                if (field.getType() == User.class) {
                    field.setAccessible(true);
                    field.set(Minecraft.getInstance(), newUser);
                    break;
                }
            }
            statusMsg = "✔ Ник изменён на: " + clean;
        } catch (Exception e) {
            statusMsg = "Ошибка смены ника: " + e.getMessage();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // Глубокий киберпанк-градиент на весь экран
        graphics.fillGradient(0, 0, this.width, this.height, 0xFF070710, 0xFF150E26);

        int neon = LVisualClient.getAnimatedGradientColor(0.0f);

        // Анимированные неоновые частицы на фоне
        for (float[] p : particles) {
            p[1] -= p[2];
            if (p[1] < 0) p[1] = 1.0f;
            int px = (int) (p[0] * this.width);
            int py = (int) (p[1] * this.height);
            int sz = (int) p[3];
            graphics.fill(px, py, px + sz, py + sz, (0x88000000 | (neon & 0x00FFFFFF)));
        }

        // Центральный неоновый логотип LVISUAL
        int cx = this.width / 2;
        int cy = this.height / 2;
        graphics.pose().pushPose();
        graphics.pose().translate(cx, cy - 82, 0);
        graphics.pose().scale(2.4f, 2.4f, 1.0f);
        graphics.drawCenteredString(this.font, "LVISUAL", 0, 0, neon);
        graphics.pose().popPose();

        graphics.drawCenteredString(this.font, "ARS3NBAR OS // NEURAL VISUAL ENGINE 1.21", cx, cy - 55, 0xFF8BE9FD);

        // Рамка блока смены ника слева сверху
        graphics.fill(10, 10, 172, 96, 0xAA0B0B16);
        graphics.renderOutline(10, 10, 162, 86, neon);
        graphics.drawString(this.font, "✦ Профиль: " + Minecraft.getInstance().getUser().getName(), 16, 18, 0xFFF8F8F2, true);
        if (!statusMsg.isEmpty()) {
            graphics.drawString(this.font, statusMsg, 16, 84, 0xFF50FA7B, true);
        }

        super.render(graphics, mouseX, mouseY, partialTicks);
    }
}

