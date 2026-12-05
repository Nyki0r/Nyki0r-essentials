package dev.nyki0r.essentials.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nyki0r.essentials.DropGuardConfig;
import dev.nyki0r.essentials.client.screen.HubScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class NykiEssentialsClient implements ClientModInitializer {
    public static final String MOD_ID = "nyki0r_essentials";

    private static KeyMapping openHubKey;

    @Override
    public void onInitializeClient() {
        DropGuardConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        openHubKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nyki0r_essentials.open_hub",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHubKey.consumeClick()) {
                if (client.screen == null) {
                    ScreenCompat.open(new HubScreen(null));
                }
            }
        });
    }
}
