package ru.ars3nbar.visuals.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;
import ru.ars3nbar.visuals.render.Render3DUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCirclesModule extends VisualModule {
    private static class CircleWave {
        final Vec3 pos;
        final long birthTime;
        CircleWave(Vec3 pos) { this.pos = pos; this.birthTime = System.currentTimeMillis(); }
    }

    private final List<CircleWave> waves = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCirclesModule() {
        super("Jump Circles", "Неоновые 3D-кольца на земле при прыжках", Category.WORLD_3D, true);
    }

    @Override
    public void onTick() {
        Player p = Minecraft.getInstance().player;
        if (p == null) return;
        if (wasOnGround && !p.onGround()) {
            waves.add(new CircleWave(p.position().add(0, 0.03, 0)));
        }
        wasOnGround = p.onGround();
    }

    @Override
    public void onRender3D(PoseStack poseStack, float partialTicks) {
        if (waves.isEmpty()) return;
        long now = System.currentTimeMillis();
        Render3DUtil.setup3DRender();

        Iterator<CircleWave> it = waves.iterator();
        while (it.hasNext()) {
            CircleWave w = it.next();
            float progress = (now - w.birthTime) / 900.0f;
            if (progress >= 1.0f) {
                it.remove();
                continue;
            }
            float radius = 0.25f + progress * 1.45f;
            int alpha = (int) ((1.0f - progress) * 255);
            int baseCol = LVisualClient.getAnimatedGradientColor(progress * 3.0f);
            int finalCol = (alpha << 24) | (baseCol & 0x00FFFFFF);

            Render3DUtil.drawCircle(poseStack, w.pos, radius, 36, finalCol);
            Render3DUtil.drawCircle(poseStack, w.pos, radius * 0.72f, 36, finalCol);
        }
        Render3DUtil.end3DRender();
    }
}
