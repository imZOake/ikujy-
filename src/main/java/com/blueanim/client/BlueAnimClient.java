package com.blueanim.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Registers the G key; pressing it in-game plays the cutscene with the pressing player's skin and name. */
public final class BlueAnimClient implements ClientModInitializer {
    public static KeyBinding PLAY_KEY;

    @Override
    public void onInitializeClient() {
        PLAY_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.blueanim.play", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.blueanim"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (PLAY_KEY.wasPressed()) {
                if (client.player != null && client.world != null && client.currentScreen == null) start(client);
            }
        });
    }

    private static void start(MinecraftClient client) {
        var player = client.player;
        var skin = player.getSkinTextures();           // the skin of the player who pressed the key
        String name = player.getGameProfile().getName();
        client.setScreen(new CutsceneScreen(skin, name));
    }
}
