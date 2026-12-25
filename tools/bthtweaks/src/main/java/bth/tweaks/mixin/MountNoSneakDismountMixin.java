package bth.tweaks.mixin;

import bth.tweaks.util.Mounts;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sneak never dismounts a flying or diving mount; sneak descends there and Alt+R dismounts
 * (bth.tweaks.compat.MountControls). Vanilla dismounts in Player.rideTick when wantsToStopRiding.
 */
@Mixin(value = Player.class, remap = false)
public abstract class MountNoSneakDismountMixin {
    @Inject(method = "m_36342_", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$noSneakDismountFromFlyer(CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;
        // Client side too: Upgrade Aquatic clears the sneak input of a client player that "wants to
        // stop riding", which would stop sneak from descending.
        if (Mounts.isFlyer(self.m_20202_()) && Mounts.controlsActive(self)) {
            cir.setReturnValue(false);
        }
    }
}
