package dev.nyki0r.essentials.client.screen;

import dev.nyki0r.essentials.DropGuardConfig;
import dev.nyki0r.essentials.client.ScreenCompat;
import dev.nyki0r.essentials.client.gfx.Glass;
import dev.nyki0r.essentials.client.gfx.PixelArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Drop-Guard-Menü im Frost-Glas-Look. */
public class DropGuardScreen extends Screen {
    private static final int PW = 250;
    private static final int BH = 22;
    private static final int GAP = 6;

    private record Btn(int x, int y, int w, int h, Supplier<Component> label, Runnable action,
                       BooleanSupplier active, BooleanSupplier accent) {}

    private final Screen parent;
    private final List<Btn> btns = new ArrayList<>();
    private int px, py, ph, infoY;

    public DropGuardScreen(Screen parent) {
        super(Component.translatable("screen.nyki0r_essentials.dropguard.title"));
        this.parent = parent;
    }

    private ItemStack heldItem() {
        var player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : player.getMainHandItem();
    }

    @Override
    protected void init() {
        btns.clear();
        ph = 46 + 3 * (BH + GAP) + 16 + BH + 14;
        px = (this.width - PW) / 2;
        py = (this.height - ph) / 2;
        int x = px + 14, w = PW - 28;
        int y = py + 46;

        btns.add(new Btn(x, y, w, BH,
                () -> Component.translatable(DropGuardConfig.isEnabled()
                        ? "screen.nyki0r_essentials.dropguard.enabled"
                        : "screen.nyki0r_essentials.dropguard.disabled"),
                () -> DropGuardConfig.setEnabled(!DropGuardConfig.isEnabled()),
                () -> true, DropGuardConfig::isEnabled));
        y += BH + GAP;

        btns.add(new Btn(x, y, w, BH,
                () -> Component.translatable("screen.nyki0r_essentials.dropguard.add_items"),
                () -> ScreenCompat.open(new AddItemsScreen(this)),
                () -> true, () -> false));
        y += BH + GAP;

        btns.add(new Btn(x, y, w, BH,
                () -> {
                    ItemStack held = heldItem();
                    if (held.isEmpty()) return Component.translatable("screen.nyki0r_essentials.dropguard.hand_empty");
                    return Component.translatable(DropGuardConfig.isProtected(held)
                            ? "screen.nyki0r_essentials.dropguard.unprotect_hand"
                            : "screen.nyki0r_essentials.dropguard.protect_hand");
                },
                () -> DropGuardConfig.toggle(heldItem()),
                () -> !heldItem().isEmpty(), () -> false));
        y += BH + GAP;

        infoY = y + 3;
        y += 16;

        btns.add(new Btn(x, y, w, BH,
                () -> Component.translatable("screen.nyki0r_essentials.back"),
                this::onClose, () -> true, () -> false));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        Glass.panel(g, px, py, PW, ph);
        PixelArt.draw(g, PixelArt.LOCK, px + PW / 2 - 8, py + 4, 1);
        Glass.text(g, this.font, this.title, px + PW / 2, py + 26, Glass.GOLD);

        for (Btn b : btns) {
            boolean hover = Glass.inside(mouseX, mouseY, b.x(), b.y(), b.w(), b.h());
            Glass.button(g, this.font, b.x(), b.y(), b.w(), b.h(), b.label().get(),
                    hover, b.active().getAsBoolean(), b.accent().getAsBoolean());
        }

        Glass.text(g, this.font, Component.translatable("screen.nyki0r_essentials.dropguard.count",
                DropGuardConfig.protectedIds().size()), px + PW / 2, infoY, Glass.MUTED);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Btn b : btns) {
                if (Glass.inside(event.x(), event.y(), b.x(), b.y(), b.w(), b.h())) {
                    if (b.active().getAsBoolean()) {
                        Glass.clickSound();
                        b.action().run();
                    }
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
