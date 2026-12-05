package dev.nyki0r.essentials.client.screen;

import dev.nyki0r.essentials.DropGuardConfig;
import dev.nyki0r.essentials.client.ScreenCompat;
import dev.nyki0r.essentials.client.gfx.Glass;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Item-Auswahl für Drop Guard: scrollbares Raster mit allen Items, Suche,
 * Filter und rechts die Liste der geschützten Items.
 */
public class AddItemsScreen extends Screen {
    private static final int CELL = 22;
    private static final int ROW_H = 20;

    private record Entry(String id, ItemStack stack, String name, String lower) {}

    private static List<Entry> ALL;
    private static final Map<String, Entry> BY_ID = new HashMap<>();

    private static void ensureEntries() {
        if (ALL != null) return;
        ALL = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            ItemStack stack = new ItemStack(item);
            String name = stack.getHoverName().getString();
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            Entry e = new Entry(id, stack, name, name.toLowerCase(Locale.ROOT));
            ALL.add(e);
            BY_ID.put(id, e);
        }
    }

    private final Screen parent;
    private EditBox search;
    private final List<Entry> filtered = new ArrayList<>();
    private boolean onlyProtected = false;
    private int scroll = 0;

    // Layout
    private int px, py, pw, ph;
    private int lx, lw, rx, rw, bodyTop, bodyBottom;
    private int fx, fy, fw;           // Suchfeld
    private int chipY;
    private int gx, gy, gw, gh, cols; // Raster
    private int backX, backY, backW;

    public AddItemsScreen(Screen parent) {
        super(Component.translatable("screen.nyki0r_essentials.add.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ensureEntries();

        pw = Math.min(this.width - 20, 580);
        ph = Math.min(this.height - 20, 320);
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;

        bodyTop = py + 46;
        bodyBottom = py + ph - 10;
        rw = 130;
        rx = px + pw - 10 - rw;
        lx = px + 10;
        lw = rx - 8 - lx;

        fx = lx + 8;
        fy = bodyTop + 8;
        fw = lw - 16;
        chipY = fy + 24;
        gx = lx + 8;
        gy = chipY + 20;
        gw = lw - 16 - 8;
        cols = Math.max(1, gw / CELL);
        gh = bodyBottom - 18 - gy;

        backW = 60;
        backX = px + pw - 10 - backW;
        backY = py + 13;

        String old = search == null ? "" : search.getValue();
        search = new EditBox(this.font, fx + 6, fy, fw - 12, 18,
                Component.translatable("screen.nyki0r_essentials.add.search"));
        search.setBordered(false);
        search.setHint(Component.translatable("screen.nyki0r_essentials.add.search"));
        search.setValue(old);
        search.setResponder(s -> { scroll = 0; refilter(); });
        this.addRenderableWidget(search);
        this.setInitialFocus(search);

        refilter();
    }

    private void refilter() {
        filtered.clear();
        String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        for (Entry e : ALL) {
            if (onlyProtected && !DropGuardConfig.isProtectedId(e.id())) continue;
            if (!q.isEmpty() && !e.lower().contains(q) && !e.id().contains(q)) continue;
            filtered.add(e);
        }
        scroll = Math.min(scroll, maxScroll());
    }

    private int totalRows() {
        return (filtered.size() + cols - 1) / cols;
    }

    private int maxScroll() {
        return Math.max(0, totalRows() * CELL - gh);
    }

    /** Das Glas-Layout liegt hinter den Widgets (Suchfeld), daher im Hintergrund gezeichnet. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);

        Glass.panel(g, px, py, pw, ph);
        Glass.panel(g, lx, bodyTop, lw, bodyBottom - bodyTop);
        Glass.panel(g, rx, bodyTop, rw, bodyBottom - bodyTop);
        // Suchfeld
        Glass.body(g, fx, fy, fw, 18, Glass.FIELD);
        Glass.edge(g, fx, fy, fw, 18, 0x55FFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        // Kopf
        Glass.body(g, px + 12, py + 10, 26, 26, Glass.GOLD);
        Glass.lockBadge(g, px + 19, py + 17);
        g.drawString(this.font, this.title, px + 46, py + 13, Glass.GOLD);
        g.drawString(this.font, Component.translatable("screen.nyki0r_essentials.add.sub"),
                px + 46, py + 25, Glass.MUTED);
        Glass.button(g, this.font, backX, backY, backW, 20,
                Component.translatable("screen.nyki0r_essentials.back"),
                Glass.inside(mouseX, mouseY, backX, backY, backW, 20), true, false);

        // Filter-Chips
        drawChip(g, fx, chipY, Component.translatable("screen.nyki0r_essentials.add.all"),
                !onlyProtected, mouseX, mouseY);
        drawChip(g, fx + chipWidth("screen.nyki0r_essentials.add.all") + 6, chipY,
                Component.translatable("screen.nyki0r_essentials.add.protected"),
                onlyProtected, mouseX, mouseY);

        // Raster
        Entry hovered = null;
        int max = maxScroll();
        scroll = Math.min(scroll, max);
        g.enableScissor(gx, gy, gx + cols * CELL, gy + gh);
        int firstRow = scroll / CELL;
        int lastRow = Math.min(totalRows() - 1, (scroll + gh) / CELL);
        for (int row = firstRow; row <= lastRow; row++) {
            for (int c = 0; c < cols; c++) {
                int idx = row * cols + c;
                if (idx >= filtered.size()) break;
                Entry e = filtered.get(idx);
                int cx = gx + c * CELL;
                int cy = gy + row * CELL - scroll;
                boolean hover = Glass.inside(mouseX, mouseY, gx, gy, cols * CELL, gh)
                        && Glass.inside(mouseX, mouseY, cx, cy, CELL - 2, CELL - 2);
                if (hover) hovered = e;
                boolean on = DropGuardConfig.isProtectedId(e.id());
                Glass.card(g, cx, cy, CELL - 2, CELL - 2, hover);
                if (on) Glass.glow(g, cx, cy, CELL - 2, CELL - 2);
                g.renderItem(e.stack(), cx + 2, cy + 2);
                if (on) Glass.lockBadge(g, cx + CELL - 2 - 9, cy + CELL - 2 - 9);
            }
        }
        g.disableScissor();

        if (filtered.isEmpty()) {
            Glass.text(g, this.font, Component.translatable("screen.nyki0r_essentials.add.none"),
                    gx + gw / 2, gy + 20, Glass.MUTED);
        }

        // Scrollleiste
        if (max > 0) {
            int trackX = gx + cols * CELL + 2;
            g.fill(trackX, gy, trackX + 3, gy + gh, 0x30FFFFFF);
            int thumbH = Math.max(14, gh * gh / (gh + max));
            int thumbY = gy + (int) ((long) (gh - thumbH) * scroll / max);
            g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, Glass.GOLD);
        }

        // Name des Items unter dem Mauszeiger
        if (hovered != null) {
            g.drawString(this.font, this.font.plainSubstrByWidth(hovered.name(), lw - 16),
                    lx + 8, bodyBottom - 14, Glass.TEXT);
        }

        // Rechte Liste
        List<String> ids = DropGuardConfig.protectedIds();
        g.drawString(this.font, Component.translatable("screen.nyki0r_essentials.add.list", ids.size()),
                rx + 8, bodyTop + 9, Glass.GOLD);
        if (ids.isEmpty()) {
            g.drawString(this.font, this.font.plainSubstrByWidth(
                    Component.translatable("screen.nyki0r_essentials.add.empty").getString(), rw - 16),
                    rx + 8, bodyTop + 28, Glass.MUTED);
        }
        int rows = rightRows();
        int shown = Math.min(rows, ids.size());
        for (int i = 0; i < shown; i++) {
            String id = ids.get(i);
            Entry e = BY_ID.get(id);
            int ry = bodyTop + 24 + i * ROW_H;
            boolean hover = Glass.inside(mouseX, mouseY, rx + 6, ry, rw - 12, ROW_H - 2);
            Glass.card(g, rx + 6, ry, rw - 12, ROW_H - 2, hover);
            if (e != null) g.renderItem(e.stack(), rx + 8, ry);
            String name = e != null ? e.name() : id;
            g.drawString(this.font, this.font.plainSubstrByWidth(name, rw - 12 - 20 - 14),
                    rx + 26, ry + 5, Glass.TEXT);
            g.drawString(this.font, "x", rx + rw - 16, ry + 5, hover ? Glass.GOLD : Glass.MUTED);
        }
        if (ids.size() > shown) {
            g.drawString(this.font, Component.translatable("screen.nyki0r_essentials.add.more", ids.size() - shown),
                    rx + 8, bodyTop + 24 + shown * ROW_H + 2, Glass.MUTED);
        }
    }

    private int rightRows() {
        return Math.max(1, (bodyBottom - bodyTop - 24 - 14) / ROW_H);
    }

    private int chipWidth(String key) {
        return this.font.width(Component.translatable(key)) + 16;
    }

    private void drawChip(GuiGraphics g, int x, int y, Component label, boolean active, int mx, int my) {
        int w = this.font.width(label) + 16;
        boolean hover = Glass.inside(mx, my, x, y, w, 14);
        if (active) {
            Glass.body(g, x, y, w, 14, 0xE6FFCF4D);
            Glass.edge(g, x, y, w, 14, 0xCCFFFFFF);
            g.drawString(this.font, label, x + 8, y + 3, Glass.DARK);
        } else {
            Glass.card(g, x, y, w, 14, hover);
            g.drawString(this.font, label, x + 8, y + 3, Glass.TEXT);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x(), my = event.y();

            if (Glass.inside(mx, my, backX, backY, backW, 20)) {
                Glass.clickSound();
                onClose();
                return true;
            }

            int allW = chipWidth("screen.nyki0r_essentials.add.all");
            int protW = chipWidth("screen.nyki0r_essentials.add.protected");
            if (Glass.inside(mx, my, fx, chipY, allW, 14)) {
                Glass.clickSound(); onlyProtected = false; scroll = 0; refilter(); return true;
            }
            if (Glass.inside(mx, my, fx + allW + 6, chipY, protW, 14)) {
                Glass.clickSound(); onlyProtected = true; scroll = 0; refilter(); return true;
            }

            if (Glass.inside(mx, my, gx, gy, cols * CELL, gh)) {
                int c = (int) ((mx - gx) / CELL);
                int row = (int) ((my - gy + scroll) / CELL);
                int idx = row * cols + c;
                if (c < cols && idx >= 0 && idx < filtered.size()) {
                    Glass.clickSound();
                    DropGuardConfig.toggleId(filtered.get(idx).id());
                    if (onlyProtected) refilter();
                    return true;
                }
            }

            List<String> ids = DropGuardConfig.protectedIds();
            int shown = Math.min(rightRows(), ids.size());
            for (int i = 0; i < shown; i++) {
                int ry = bodyTop + 24 + i * ROW_H;
                if (Glass.inside(mx, my, rx + 6, ry, rw - 12, ROW_H - 2)) {
                    Glass.clickSound();
                    DropGuardConfig.remove(ids.get(i));
                    if (onlyProtected) refilter();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (Glass.inside(mouseX, mouseY, lx, bodyTop, lw, bodyBottom - bodyTop)) {
            scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (scrollY * CELL)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClose() {
        ScreenCompat.open(parent);
    }
}
