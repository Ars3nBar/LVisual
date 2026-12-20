package ru.ars3nbar.visuals.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;
import ru.ars3nbar.visuals.render.Render3DUtil;

public class CyberHaloModule extends VisualModule {

    public CyberHaloModule() {
        super("Cyber Halo", "Вращающийся 3D-нимб и орбита над головой игрока", Category.COSMETICS, true);
    }

    @Override
    public void onRender3D(PoseStack poseStack, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.getCameraType().isFirstPerson()) return;

        Vec3 pos = p.getPosition(partialTicks).add(0, p.getBbHeight() + 0.28, 0);
        double t = System.currentTimeMillis() / 400.0;
        float bob = (float) Math.sin(t) * 0.04f;

        Render3DUtil.setup3DRender();
        Render3DUtil.drawCircle(poseStack, pos.add(0, bob, 0), 0.34f, 32, LVisualClient.primaryNeon);
        Render3DUtil.drawCircle(poseStack, pos.add(0, bob + 0.06, 0), 0.24f, 32, LVisualClient.secondaryNeon);
        Render3DUtil.end3DRender();
    }
}
