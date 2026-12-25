package bth.tweaks.mixin;

import bth.tweaks.compat.MountControlsClient;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets mount auto-forward keep the forward key held by swallowing its release (MountControlsClient). */
@Mixin(value = KeyboardHandler.class, remap = false)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "m_90893_", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$mountCruise(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (MountControlsClient.onKey(key, scancode, action)) {
            ci.cancel();
        }
    }
}
