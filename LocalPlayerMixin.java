package dev.nyki0r.essentials.mixin;

import dev.nyki0r.essentials.DropGuardConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blockiert das Wegwerfen per Drop-Taste (Q), wenn das Item in der Hand geschützt ist. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void nyki0r$guardDrop(boolean all, CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (DropGuardConfig.shouldBlock(self.getMainHandItem())) {
            cir.setReturnValue(false);
        }
    }
}
