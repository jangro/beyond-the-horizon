package bth.tweaks.mixin.compat;

import bth.tweaks.util.Mounts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dragon Mounts shows its climb and descend keys three seconds after mounting, on top of BTH Tweaks'
 * mount tips (MountTips), which already list them. Keep it on servers without the mount controls,
 * where the tips do not cover flying.
 */
@Mixin(targets = "com.github.kay9.dragonmounts.client.MountControlsMessenger", remap = false)
public abstract class DragonControlsMessageMixin {
    @Inject(method = "sendControlsMessage", at = @At("HEAD"), cancellable = true, remap = false)
    private static void bth$coveredByMountTips(CallbackInfo ci) {
        if (Mounts.serverHasControls) {
            ci.cancel();
        }
    }
}
