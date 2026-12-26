package bth.tweaks.mixin.compat;

import com.github.alexthe668.domesticationinnovation.server.misc.LanternRequest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Domestication Innovation: when a tamed mob unloads, it is remembered for the Wayward Lantern with its
 * owner's UUID. A mob that counts as tamed but has no owner was stored with a null UUID, and the next
 * world save crashed the server writing it. Such a record can never be recalled, so it is dropped.
 */
@Mixin(targets = "com.github.alexthe668.domesticationinnovation.server.misc.DIWorldData", remap = false)
public abstract class DomesticationLanternMixin {
    @Inject(method = "addLanternRequest", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$skipOwnerless(LanternRequest request, CallbackInfo ci) {
        if (request.getPetUUID() == null || request.getOwnerUUID() == null) {
            ci.cancel();
        }
    }
}
