package ru.ars3nbar.visuals.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.ars3nbar.visuals.core.LVisualClient;
import ru.ars3nbar.visuals.core.VisualModule;
import ru.ars3nbar.visuals.render.Render3DUtil;

public class TrajectoriesModule extends VisualModule {

    public TrajectoriesModule() {
        super("Trajectories", "3D-дуга баллистической траектории своих снарядов и жемчуга", Category.WORLD_3D, true);
    }

    @Override
    public void onRender3D(PoseStack poseStack, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        ItemStack stack = player.getMainHandItem();
        Item item = stack.getItem();
        if (!(item instanceof BowItem || item instanceof CrossbowItem || item instanceof EnderpearlItem
                || item instanceof SnowballItem || item instanceof EggItem || item instanceof TridentItem
                || item instanceof ThrowablePotionItem)) {
            return;
        }

        float velocity = 1.5f;
        float gravity = 0.03f;
        if (item instanceof BowItem) {
            int useTicks = player.getTicksUsingItem();
            float power = BowItem.getPowerForTime(useTicks > 0 ? useTicks : 20);
            velocity = power * 3.0f;
            gravity = 0.05f;
        } else if (item instanceof CrossbowItem) {
            velocity = 3.15f;
            gravity = 0.05f;
        } else if (item instanceof TridentItem) {
            velocity = 2.5f;
            gravity = 0.05f;
        } else if (item instanceof ThrowablePotionItem) {
            velocity = 0.5f;
            gravity = 0.05f;
        }

        Vec3 pos = player.getEyePosition(partialTicks).add(0, -0.1, 0);
        Vec3 look = player.getViewVector(partialTicks);
        Vec3 motion = look.normalize().scale(velocity);

        Render3DUtil.setup3DRender();
        for (int step = 0; step < 120; step++) {
            Vec3 nextPos = pos.add(motion);
            BlockHitResult hit = mc.level.clip(new ClipContext(pos, nextPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            int col = LVisualClient.getAnimatedGradientColor(step * 0.15f);

            if (hit.getType() != HitResult.Type.MISS) {
                Render3DUtil.drawLine(poseStack, pos, hit.getLocation(), col);
                Render3DUtil.drawCircle(poseStack, hit.getLocation().add(0, 0.02, 0), 0.45f, 24, LVisualClient.primaryNeon);
                break;
            }

            Render3DUtil.drawLine(poseStack, pos, nextPos, col);
            pos = nextPos;
            motion = motion.scale(0.99).subtract(0, gravity, 0);
        }
        Render3DUtil.end3DRender();
    }
}
