package dev.nyki0r.essentials.client.screen;

import dev.nyki0r.essentials.client.ScreenCompat;
import dev.nyki0r.essentials.client.gfx.PixelArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;

/**
 * Hauptmenü: jedes Feature ist eine Kachel mit Bild + Text und Hover-Effekt.
 * Weitere Features werden einfach in {@link #addTiles()} ergänzt.
 */
public class HubScreen extends Screen {
    private static final int TILE_W = 130;
    private static final int TILE_H = 150;
    private static final int GAP = 14;

    private record Tile(int number, Component name, Component desc, String[] art, int accent, Runnable action) {}

    private final Screen parent;
    private final List<Tile> tiles = new ArrayList<>();
    private float[] hover = new float[0];

    public HubScreen(Screen parent) {
        super(Component.translatable("screen.nyki0r_essentials.hub.title"));
        this.parent = parent;
    }

    private void addTiles() {
        tiles.clear();
        // Feature 1: DROP GUARD
        tiles.add(new Tile(
                1,
                Component.translatable("feature.nyki0r_essentials.dropguard.name"),
                Component.translatable("feature.nyki0r_essentials.dropguard.desc"),
                PixelArt.LOCK,
                0xFFF2B632,
                () -> ScreenCompat.open(new DropGuardScreen(this))
        ));
        // Weitere Features hier ergänzen: tiles.add(new Tile(2, ...));
    }

    @Override
    protected void init() {
        addTiles();
        if (hover.length != tiles.size()) hover = new float[tiles.size()];
    }

    private int tileX(int i) {
        int total = tiles.size() * TILE_W + (tiles.size() - 1) * GAP;
        return (this.width - total) / 2 + i * (TILE_W + GAP);
    }

    private int tileY() {
        return (this.height - TILE_H) / 2 + 8;
    }

    private boolean over(int i, double mx, double my) {
        int x = tileX(i), y = tileY();
        return mx >= x && mx < x + TILE_W && my >= y && my < y + TILE_H;
    }

    private static int lerp(int a, int b, float t) {
        int aa = a >>> 24, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = b >>> 24, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    private void centered(GuiGraphics g, Component text, int cx, int y, int color) {
        g.drawString(this.font, text, cx - this.font.width(text) / 2, y, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        centered(g, this.title, this.width / 2, tileY() - 52, 0xFFFFFFFF);
        centered(g, Component.translatable("screen.nyki0r_essentials.hub.subtitle"),
                this.width / 2, tileY() - 38, 0xFF9AA4B5);

        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            int x = tileX(i), y = tileY();

            // sanft zum Ziel animieren (Hover-Effekt)
            float target = over(i, mouseX, mouseY) ? 1f : 0f;
            hover[i] += (target - hover[i]) * 0.3f;
            float h = hover[i];

            int ty = y + Math.round(-4 * h);               // Kachel hebt sich leicht an

            // Schatten
            g.fill(x + 3, ty + 4, x + TILE_W + 3, ty + TILE_H + 4, lerp(0x55000000, 0x88000000, h));
            // Hintergrund
            g.fill(x, ty, x + TILE_W, ty + TILE_H, lerp(0xF0161B25, 0xF02A3345, h));
            // Rahmen (wird bei Hover farbig und dicker)
            int border = lerp(0xFF3A4252, t.accent(), h);
            int bw = h > 0.5f ? 2 : 1;
            g.fill(x, ty, x + TILE_W, ty + bw, border);
            g.fill(x, ty + TILE_H - bw, x + TILE_W, ty + TILE_H, border);
            g.fill(x, ty, x + bw, ty + TILE_H, border);
            g.fill(x + TILE_W - bw, ty, x + TILE_W, ty + TILE_H, border);

            // Nummer-Badge
            g.fill(x + 6, ty + 6, x + 22, ty + 20, lerp(0xFF2A3140, t.accent(), h));
            String num = String.valueOf(t.number());
            g.drawString(this.font, num, x + 14 - this.font.width(num) / 2, ty + 10,
                    h > 0.5f ? 0xFF1A1405 : 0xFFFFFFFF);

            // Bild (wächst bei Hover von 4 auf 5 Pixel pro Bildpunkt)
            int px = h > 0.5f ? 5 : 4;
            int artSize = 16 * px;
            PixelArt.draw(g, t.art(), x + (TILE_W - artSize) / 2, ty + 26 + Math.round(-2 * h), px);

            // Text
            centered(g, t.name(), x + TILE_W / 2, ty + 116, lerp(0xFFFFFFFF, t.accent(), h));
            var lines = this.font.split(t.desc(), TILE_W - 16);
            int ly = ty + 130;
            for (int l = 0; l < Math.min(2, lines.size()); l++) {
                var seq = lines.get(l);
                g.drawString(this.font, seq, x + (TILE_W - this.font.width(seq)) / 2, ly,
                        lerp(0xFF7C879A, 0xFFD5DCE8, h));
                ly += 10;
            }
        }

        centered(g, Component.translatable("screen.nyki0r_essentials.hub.hint"),
                this.width / 2, this.height - 22, 0xFF6C7686);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (int i = 0; i < tiles.size(); i++) {
                if (over(i, event.x(), event.y())) {
                    Minecraft.getInstance().getSoundManager()
                            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    tiles.get(i).action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        ScreenCompat.open(parent);
    }
}
