package dev.nyki0r.essentials.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Einziger Ort, an dem Screens geöffnet werden.
 * In 26.2 heißt die Methode setScreen (vorher setScreen).
 */
public final class ScreenCompat {
    private ScreenCompat() {}

    public static void open(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }
}
