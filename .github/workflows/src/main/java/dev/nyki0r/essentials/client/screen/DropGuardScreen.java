package dev.nyki0r.essentials.client.screen;

import dev.nyki0r.essentials.DropGuardConfig;
import dev.nyki0r.essentials.client.ScreenCompat;
import dev.nyki0r.essentials.client.gfx.PixelArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Einstellungen für Drop Guard. */
public class DropGuardScreen extends Screen {
    private static final int W = 220;
    private static final int MAX_LIST = 7;

    private final Screen parent;
    private int listEndY = 0;
    private int moreCount = 0;

    public DropGuardScreen(Screen parent) {
        super(Component.translatable("screen.nyki0r_essentials.dropguard.title"));
        this.parent = parent;
    }

    private ItemStack heldItem() {
        var player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : player.getMainHandItem();
    }

    private static String pretty(String id) {
        String s = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        return s.replace('_', ' ');
    }

    private static Component enabledLabel() {
        return Component.translatable(DropGuardConfig.isEnabled()
                ? "screen.nyki0r_essentials.dropguard.enabled"
                : "screen.nyki0r_essentials.dropguard.disabled");
    }

    @Override
    protected void init() {
        int x = this.width / 2 - W / 2;
        int y = 62;

        // 1) Ein/Aus
        this.addRenderableWidget(Button.builder(enabledLabel(), b -> {
            DropGuardConfig.setEnabled(!DropGuardConfig.isEnabled());
            b.setMessage(enabledLabel());
        }).bounds(x, y, W, 20).build());
        y += 24;

        // 2) Item in der Hand schützen / freigeben
        ItemStack held = heldItem();
        Component handLabel;
        if (held.isEmpty()) {
            handLabel = Component.translatable("screen.nyki0r_essentials.dropguard.hand_empty");
        } else if (DropGuardConfig.isProtected(held)) {
            handLabel = Component.translatable("screen.nyki0r_essentials.dropguard.unprotect_hand");
        } else {
            handLabel = Component.translatable("screen.nyki0r_essentials.dropguard.protect_hand");
        }
        Button handButton = Button.builder(handLabel, b -> {
            DropGuardConfig.toggle(heldItem());
            this.rebuildWidgets();
        }).bounds(x, y, W, 20).build();
        handButton.active = !held.isEmpty();
        this.addRenderableWidget(handButton);
        y += 40;

        // 3) Liste der geschützten Items (Klick = entfernen)
        List<String> ids = DropGuardConfig.protectedIds();
        int shown = Math.min(MAX_LIST, ids.size());
        for (int i = 0; i < shown; i++) {
            String id = ids.get(i);
            this.addRenderableWidget(Button.builder(Component.literal("x  " + pretty(id)), b -> {
                DropGuardConfig.remove(id);
                this.rebuildWidgets();
            }).bounds(x, y, W, 18).build());
            y += 20;
        }
        listEndY = y;
        moreCount = ids.size() - shown;

        // 4) Fertig
        this.addRenderableWidget(Button.builder(Component.translatable("screen.nyki0r_essentials.done"),
                b -> this.onClose()).bounds(x, this.height - 32, W, 20).build());
    }

    private void centered(GuiGraphics g, Component text, int cx, int y, int color) {
        g.drawString(this.font, text, cx - this.font.width(text) / 2, y, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        PixelArt.draw(g, PixelArt.LOCK, this.width / 2 - 16, 8, 2);
        centered(g, this.title, this.width / 2, 44, 0xFFF2B632);

        int cx = this.width / 2;
        if (DropGuardConfig.protectedIds().isEmpty()) {
            centered(g, Component.translatable("screen.nyki0r_essentials.dropguard.none"), cx, 124, 0xFF7C879A);
        } else {
            centered(g, Component.translatable("screen.nyki0r_essentials.dropguard.list"), cx, 112, 0xFF9AA4B5);
            if (moreCount > 0) {
                centered(g, Component.translatable("screen.nyki0r_essentials.dropguard.more", moreCount),
                        cx, listEndY + 2, 0xFF7C879A);
            }
        }
    }

    @Override
    public void onClose() {
        ScreenCompat.open(parent);
    }
}
