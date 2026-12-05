package dev.nyki0r.essentials.client.gfx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** Zeichenhelfer für den Frost-Glas-Look: halbtransparente Flächen, helle Kanten, goldener Glow. */
public final class Glass {
    private Glass() {}

    public static final int PANEL = 0x70121C3C;
    public static final int EDGE = 0x66FFFFFF;
    public static final int SHINE = 0x55FFFFFF;
    public static final int CARD = 0x26FFFFFF;
    public static final int CARD_HOVER = 0x48FFFFFF;
    public static final int FIELD = 0x55000000;
    public static final int GOLD = 0xFFFFCF4D;
    public static final int DARK = 0xFF1C1503;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFFC4CCE0;

    /** Fläche mit abgeschnittenen Ecken (wirkt abgerundet). */
    public static void body(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
    }

    public static void edge(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y, x + w - 1, y + 1, color);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private static void ring(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** Große Glasfläche. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        body(g, x, y, w, h, PANEL);
        edge(g, x, y, w, h, EDGE);
        g.fill(x + 2, y + 1, x + w - 2, y + 2, SHINE);
    }

    /** Kleine Karte, bei Hover heller. */
    public static void card(GuiGraphics g, int x, int y, int w, int h, boolean hover) {
        body(g, x, y, w, h, hover ? CARD_HOVER : CARD);
        edge(g, x, y, w, h, hover ? 0x99FFFFFF : 0x44FFFFFF);
    }

    /** Goldener Rahmen mit Leuchten außen herum. */
    public static void glow(GuiGraphics g, int x, int y, int w, int h) {
        ring(g, x - 3, y - 3, w + 6, h + 6, 0x28FFCF4D);
        ring(g, x - 2, y - 2, w + 4, h + 4, 0x55FFCF4D);
        ring(g, x - 1, y - 1, w + 2, h + 2, 0x99FFCF4D);
        ring(g, x, y, w, h, GOLD);
    }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static void text(GuiGraphics g, Font font, Component text, int cx, int y, int color) {
        g.drawString(font, text, cx - font.width(text) / 2, y, color);
    }

    public static void button(GuiGraphics g, Font font, int x, int y, int w, int h,
                              Component label, boolean hover, boolean active, boolean accent) {
        if (accent && active) {
            body(g, x, y, w, h, hover ? 0xFFFFDC7A : 0xE6FFCF4D);
            edge(g, x, y, w, h, 0xCCFFFFFF);
            text(g, font, label, x + w / 2, y + (h - 8) / 2, DARK);
        } else {
            card(g, x, y, w, h, hover && active);
            text(g, font, label, x + w / 2, y + (h - 8) / 2, active ? TEXT : 0xFF8A93AB);
        }
    }

    /** Kleines goldenes Schloss-Abzeichen (11x11). */
    public static void lockBadge(GuiGraphics g, int x, int y) {
        body(g, x, y, 11, 11, 0xFFFFCF4D);
        g.fill(x + 3, y + 6, x + 8, y + 9, DARK);
        g.fill(x + 4, y + 3, x + 7, y + 4, DARK);
        g.fill(x + 3, y + 4, x + 4, y + 6, DARK);
        g.fill(x + 7, y + 4, x + 8, y + 6, DARK);
    }

    public static void clickSound() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
