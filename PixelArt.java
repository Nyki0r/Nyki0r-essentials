package dev.nyki0r.essentials.client.gfx;

import net.minecraft.client.gui.GuiGraphics;

/** Kleine Pixelgrafiken, nur mit fill() gezeichnet (kein Texture-API nötig). */
public final class PixelArt {
    private PixelArt() {}

    /** Goldenes Schloss, 16x16. S = Bügel, O = Umriss, G = Gold, H = Glanz, K = Schlüsselloch. */
    public static final String[] LOCK = {
        "................",
        ".....SSSSSS.....",
        "....SSSSSSSS....",
        "...SSS....SSS...",
        "...SS......SS...",
        "...SS......SS...",
        "...SS......SS...",
        "..OOOOOOOOOOOO..",
        "..OGGGGGGGGGGO..",
        "..OGHHGGGGGGGO..",
        "..OGGGGKKGGGGO..",
        "..OGGGKKKKGGGO..",
        "..OGGGGKKGGGGO..",
        "..OGGGGKKGGGGO..",
        "..OOOOOOOOOOOO..",
        "................"
    };

    private static int color(char c) {
        return switch (c) {
            case 'S' -> 0xFFC9D2DC;
            case 'O' -> 0xFF3A2A08;
            case 'G' -> 0xFFF2B632;
            case 'H' -> 0xFFFFE08A;
            case 'K' -> 0xFF3A2A08;
            default -> 0;
        };
    }

    /**
     * Zeichnet eine Pixelgrafik.
     * @param px Kantenlänge eines Bildpunkts in GUI-Pixeln
     */
    public static void draw(GuiGraphics g, String[] art, int x, int y, int px) {
        for (int row = 0; row < art.length; row++) {
            String line = art[row];
            int col = 0;
            while (col < line.length()) {
                char c = line.charAt(col);
                if (c == '.') { col++; continue; }
                int start = col;
                while (col < line.length() && line.charAt(col) == c) col++;
                g.fill(x + start * px, y + row * px, x + col * px, y + (row + 1) * px, color(c));
            }
        }
    }
}
