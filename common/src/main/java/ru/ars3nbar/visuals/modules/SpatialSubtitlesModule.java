package ru.ars3nbar.visuals.modules;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import ru.ars3nbar.visuals.audio.MusicPlayerEngine;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;

public class SpatialSubtitlesModule extends VisualModule {
    private float smoothYaw = 0f;
    private float smoothPitch = 0f;
    private boolean initialized = false;

    public SpatialSubtitlesModule() {
        super("3D Subtitles", "Объёмный 3D-текст и субтитры трека перед прицелом с инерцией", Category.WORLD_3D, true);
    }

    @Override
    public void onRender3D(PoseStack poseStack, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Camera cam = mc.gameRenderer.getMainCamera();
        float targetYaw = cam.getYRot();
        float targetPitch = cam.getXRot();

        if (!initialized) {
            smoothYaw = targetYaw;
            smoothPitch = targetPitch;
            initialized = true;
        }

        // Плавная пружинящая инерция 3D-объекта при движении головы
        smoothYaw += (targetYaw - smoothYaw) * 0.14f;
        smoothPitch += (targetPitch - smoothPitch) * 0.14f;

        String text = MusicPlayerEngine.getLiveSubtitle();
        if (text == null || text.isEmpty()) return;

        poseStack.pushPose();

        // Позиционируем 3D-объект в пространстве в 3.2 блоках перед камерой и чуть ниже прицела
        Vec3 forward = Vec3.directionFromRotation(smoothPitch + 9.0f, smoothYaw);
        poseStack.translate(forward.x * 3.2, forward.y * 3.2, forward.z * 3.2);

        // Разворачиваем 3D-плоскость к игроку с лёгким киберпанк-наклоном
        poseStack.mulPose(Axis.YP.rotationDegrees(-smoothYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(smoothPitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees((targetYaw - smoothYaw) * 0.35f));

        float scale = 0.018f;
        poseStack.scale(-scale, -scale, scale);

        Font font = mc.font;
        int width = font.width(text);
        float x = -width / 2.0f;

        RenderSystem.enableBlend();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        Matrix4f mat = poseStack.last().pose();

        // Полупрозрачная неоновая подложка в 3D-пространстве
        int neonColor = LVisualClient.getAnimatedGradientColor(0.5f);

        // Объёмный слой тени (глубина 3D)
        poseStack.pushPose();
        poseStack.translate(1.2f, 1.2f, 0.04f);
        font.drawInBatch(text, x, 0, 0xAA10101E, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
        poseStack.popPose();

        // Основной светящийся 3D-текст
        font.drawInBatch(text, x, 0, neonColor, false, mat, bufferSource, Font.DisplayMode.NORMAL, 0x55080812, 15728880);

        bufferSource.endBatch();
        poseStack.popPose();
    }
}
