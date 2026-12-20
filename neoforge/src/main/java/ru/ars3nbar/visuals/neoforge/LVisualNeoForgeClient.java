package ru.ars3nbar.visuals.neoforge;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import ru.ars3nbar.visuals.core.LVisualClient;

@Mod(value = "lvisual", dist = Dist.CLIENT)
public class LVisualNeoForgeClient {
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping(
            "key.lvisual.clickgui",
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.lvisual"
    );

    public LVisualNeoForgeClient(IEventBus modBus) {
        LVisualClient.init();

        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(OPEN_GUI_KEY));

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            while (OPEN_GUI_KEY.consumeClick()) {
                LVisualClient.toggleClickGui();
            }
            LVisualClient.onClientTick();
        });

        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post event) -> {
            LVisualClient.onRenderHud(event.getGuiGraphics(), event.getPartialTick().getGameTimeDeltaPartialTick(true));
        });

        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                LVisualClient.onRenderWorld(event.getPoseStack(), event.getPartialTick().getGameTimeDeltaPartialTick(true));
            }
        });
    }
}
