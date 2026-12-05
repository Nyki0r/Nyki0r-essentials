package dev.nyki0r.essentials.mixin;

import dev.nyki0r.essentials.DropGuardConfig;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blockiert das Wegwerfen im Inventar (Q über Slot, Klick außerhalb des Fensters). */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void nyki0r$guardContainerDrop(int containerId, int slotId, int buttonNum,
                                           ClickType input, Player player, CallbackInfo ci) {
        if (!DropGuardConfig.isEnabled()) return;
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == null || menu.containerId != containerId) return;

        if (input == ClickType.THROW) {
            if (slotId >= 0 && slotId < menu.slots.size()
                    && DropGuardConfig.shouldBlock(menu.slots.get(slotId).getItem())) {
                ci.cancel();
            }
        } else if (input == ClickType.PICKUP && slotId == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE) {
            if (DropGuardConfig.shouldBlock(menu.getCarried())) {
                ci.cancel();
            }
        }
    }
}
