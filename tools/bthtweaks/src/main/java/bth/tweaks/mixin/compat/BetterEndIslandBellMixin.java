package bth.tweaks.mixin.compat;

import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * YUNG's Better End Island rings a bell over the main island (audible about 384 blocks out) every few
 * seconds until the first dragon is summoned, and again while one respawns. In this pack players
 * spend a long time in the End before fighting the dragon, so the bell never stops. Silence it.
 * The method is added to EndDragonFight by YUNG's own mixin, so this one applies after it (higher
 * priority) and does nothing when YUNG's isn't installed (require = 0).
 */
@Mixin(value = EndDragonFight.class, priority = 1500, remap = false)
public abstract class BetterEndIslandBellMixin {
    @Inject(method = "betterendisland$tickBellSound", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void bth$noBell(CallbackInfo ci) {
        ci.cancel();
    }
}
