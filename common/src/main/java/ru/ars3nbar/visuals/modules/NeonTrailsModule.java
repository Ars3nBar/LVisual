package ru.ars3nbar.visuals.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;
import ru.ars3nbar.visuals.render.Render3DUtil;

import java.util.LinkedList;

public class NeonTrailsModule extends VisualModule {
    private static class TrailPoint {
        final Vec3 pos;
        final long time;
        TrailPoint(Vec3 pos) { this.pos = pos; this.time = System.currentTimeMillis(); }
    }

    private final LinkedList<TrailPoint> points = new LinkedList<>();

    public NeonTrailsModule() {
        super("Neon Trails", "Градиентный неоновый шлейф за игроком", Category.WORLD_3D, true);
    }

    @Override
    public void onTick() {
        Player p = Minecraft.getInstance().player;
        if (p == null) return;
        points.add(new TrailPoint(p.position().add(0, 0.25, 0)));
        long now = System.currentTimeMillis();
        while (!points.isEmpty() && now - points.getFirst().time > 750) {
            points.removeFirst();
        }
    }

    @Override
    public void onRender3D(PoseStack poseStack, float partialTicks) {
        if (points.size() < 2) return;
        Render3DUtil.setup3DRender();
        for (int i = 1; i < points.size(); i++) {
            float ratio = (float) i / points.size();
            int alpha = (int) (ratio * 240);
            int col = (alpha << 24) | (LVisualClient.getAnimatedGradientColor(i * 0.2f) & 0x00FFFFFF);
            Vec3 p1 = points.get(i - 1).pos;
            Vec3 p2 = points.get(i).pos;
            Render3DUtil.drawLine(poseStack, p1, p2, col);
            Render3DUtil.drawLine(poseStack, p1.add(0, 0.45, 0), p2.add(0, 0.45, 0), col);
        }
        Render3DUtil.end3DRender();
    }
}
