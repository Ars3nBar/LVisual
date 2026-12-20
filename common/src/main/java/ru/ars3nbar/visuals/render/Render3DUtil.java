package ru.ars3nbar.visuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class Render3DUtil {

    public static void setup3DRender() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }

    public static void end3DRender() {
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static Vec3 getCameraPos() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    public static void drawLine(PoseStack poseStack, Vec3 start, Vec3 end, int color) {
        Vec3 cam = getCameraPos();
        Matrix4f mat = poseStack.last().pose();
        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        buffer.addVertex(mat, (float) (start.x - cam.x), (float) (start.y - cam.y), (float) (start.z - cam.z)).setColor(r, g, b, a);
        buffer.addVertex(mat, (float) (end.x - cam.x), (float) (end.y - cam.y), (float) (end.z - cam.z)).setColor(r, g, b, a);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    public static void drawCircle(PoseStack poseStack, Vec3 center, float radius, int segments, int color) {
        Vec3 cam = getCameraPos();
        Matrix4f mat = poseStack.last().pose();
        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= segments; i++) {
            double angle = 2.0 * Math.PI * i / segments;
            float x = (float) (center.x - cam.x + Math.cos(angle) * radius);
            float y = (float) (center.y - cam.y);
            float z = (float) (center.z - cam.z + Math.sin(angle) * radius);
            buffer.addVertex(mat, x, y, z).setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
}
