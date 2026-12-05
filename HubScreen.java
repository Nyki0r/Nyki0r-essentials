package dev.nyki0r.essentials.client.screen;

import dev.nyki0r.essentials.client.ScreenCompat;
import dev.nyki0r.essentials.client.gfx.Glass;
import dev.nyki0r.essentials.client.gfx.PixelArt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Hauptmenü im Frost-Glas-Look: jedes Feature ist eine Glas-Kachel mit Bild + Text und Hover-Effekt.
 * Weitere Features werden einfach in {@link #addTiles()} ergänzt.
 */
public class HubScreen extends Screen {
    private static final int TILE_W = 130;
    private static final int TILE_H = 150;
    private static final int GAP = 14;

    private record Tile(int number, Component name, Component desc, String[] art, Runnable action) {}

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
        return Glass.inside(mx, my, tileX(i), tileY(), TILE_W, TILE_H);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        Glass.text(g, this.font, this.title, this.width / 2, tileY() - 52, Glass.GOLD);
        Glass.text(g, this.font, Component.translatable("screen.nyki0r_essentials.hub.subtitle"),
                this.width / 2, tileY() - 38, Glass.MUTED);

        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            int x = tileX(i);

            float target = over(i, mouseX, mouseY) ? 1f : 0f;
            hover[i] += (target - hover[i]) * 0.3f;
            float h = hover[i];
            boolean on = h > 0.5f;

            int ty = tileY() + Math.round(-4 * h);   // Kachel hebt sich bei Hover

            // Glasfläche
            Glass.body(g, x, ty, TILE_W, TILE_H, on ? 0x88202C58 : Glass.PANEL);
            Glass.edge(g, x, ty, TILE_W, TILE_H, on ? 0xCCFFFFFF : Glass.EDGE);
            g.fill(x + 2, ty + 1, x + TILE_W - 2, ty + 2, Glass.SHINE);
            if (on) Glass.glow(g, x, ty, TILE_W, TILE_H);

            // Nummer-Badge
            Glass.body(g, x + 6, ty + 6, 16, 14, on ? Glass.GOLD : 0x40FFFFFF);
            String num = String.valueOf(t.number());
            g.drawString(this.font, num, x + 14 - this.font.width(num) / 2, ty + 10,
                    on ? Glass.DARK : Glass.TEXT);

            // Bild (wächst bei Hover)
            int px = on ? 5 : 4;
            PixelArt.draw(g, t.art(), x + (TILE_W - 16 * px) / 2, ty + 26 + Math.round(-2 * h), px);

            // Text
            Glass.text(g, this.font, t.name(), x + TILE_W / 2, ty + 116, on ? Glass.GOLD : Glass.TEXT);
            var lines = this.font.split(t.desc(), TILE_W - 16);
            int ly = ty + 130;
            for (int l = 0; l < Math.min(2, lines.size()); l++) {
                var seq = lines.get(l);
                g.drawString(this.font, seq, x + (TILE_W - this.font.width(seq)) / 2, ly,
                        on ? Glass.TEXT : Glass.MUTED);
                ly += 10;
            }
        }

        Glass.text(g, this.font, Component.translatable("screen.nyki0r_essentials.hub.hint"),
                this.width / 2, this.height - 22, 0xFF9AA4C0);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (int i = 0; i < tiles.size(); i++) {
                if (over(i, event.x(), event.y())) {
                    Glass.clickSound();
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
