package ru.ars3nbar.visuals.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import ru.ars3nbar.visuals.core.LVisualClient;

public class LVisualFabricClient implements ClientModInitializer {
    public static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        LVisualClient.init();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lvisual.clickgui",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.lvisual"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                LVisualClient.toggleClickGui();
            }
            LVisualClient.onClientTick();
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            LVisualClient.onRenderHud(guiGraphics, tickCounter.getGameTimeDeltaPartialTick(true));
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            LVisualClient.onRenderWorld(context.matrixStack(), context.tickCounter().getGameTimeDeltaPartialTick(true));
        });
    }
}
