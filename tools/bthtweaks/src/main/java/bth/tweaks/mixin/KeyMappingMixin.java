package bth.tweaks.mixin;

import bth.tweaks.compat.MountControlsClient;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Auto-forward keeps going while a screen (the map, inventory, chat) is open: Forge reports in-game keys
 * as up then, so forward would be let go.
 */
@Mixin(value = KeyMapping.class, remap = false)
public abstract class KeyMappingMixin {
    @Shadow private boolean f_90817_; // isDown

    @Inject(method = "m_90857_", at = @At("HEAD"), cancellable = true, remap = false) // isDown()
    private void bth$keepForwardHeld(CallbackInfoReturnable<Boolean> cir) {
        if (MountControlsClient.isCruising() && MountControlsClient.holdsForward((KeyMapping) (Object) this, f_90817_)) {
            cir.setReturnValue(true);
        }
    }
}
