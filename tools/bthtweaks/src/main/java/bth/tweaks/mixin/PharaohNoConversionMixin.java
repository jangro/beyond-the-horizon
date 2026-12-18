package bth.tweaks.mixin;

import bth.tweaks.util.Pharaoh;
import net.minecraft.world.entity.monster.Husk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A husk that stays underwater turns into a zombie. When YUNG's Better Desert Temples' pharaoh does
 * that, the zombie keeps his gear but is no longer the pharaoh: killing it doesn't clear the temple
 * or give his drops. Pharaohs don't convert in water.
 */
@Mixin(value = Husk.class, remap = false)
public class PharaohNoConversionMixin {
    @Inject(method = "m_7593_", at = @At("HEAD"), cancellable = true, remap = false) // convertsInWater
    private void bth$pharaohStaysAHusk(CallbackInfoReturnable<Boolean> cir) {
        if (Pharaoh.is((Husk) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
