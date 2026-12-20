package ru.ars3nbar.visuals.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;
import ru.ars3nbar.visuals.render.Render3DUtil;

public class NeonWingsModule extends VisualModule {

    public NeonWingsModule() {
        super("Neon Wings", "Анимированные энергетические 3D-крылья за спиной", Category.COSMETICS, true);
    }

    @Override
    public void onRender3D(PoseStack poseStack, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.getCameraType().isFirstPerson()) return;

        Vec3 base = p.getPosition(partialTicks).add(0, 1.15, 0);
        double yawRad = Math.toRadians(p.yBodyRot + 90);
        Vec3 back = new Vec3(Math.cos(yawRad), 0, Math.sin(yawRad)).scale(-0.22);
        Vec3 right = new Vec3(-back.z, 0, back.x).normalize();

        double flap = Math.sin(System.currentTimeMillis() / 220.0) * 0.22;
        Vec3 root = base.add(back);

        Render3DUtil.setup3DRender();
        for (int side : new int[]{-1, 1}) {
            for (int feather = 0; feather < 5; feather++) {
                double spread = 0.35 + feather * 0.22;
                double height = 0.65 - feather * 0.14;
                Vec3 tip = root
                        .add(right.scale(side * spread))
                        .add(back.scale(0.8 + flap))
                        .add(0, height, 0);
                int col = LVisualClient.getAnimatedGradientColor(feather * 0.4f);
                Render3DUtil.drawLine(poseStack, root, tip, col);
            }
        }
        Render3DUtil.end3DRender();
    }
}
