package bth.tweaks.mixin.compat;

import com.serilum.barebackhorseriding_common_forge.util.Util;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Bareback Horse Riding slows down players who ride a horse without a saddle. It decides whether a
 * horse has a saddle by reading the horse's "saddled" data flag instead of asking the horse, so
 * mounts that are always saddled without a saddle item (Iron's Spells summoned steed, and any other
 * mod mount that overrides isSaddled) count as bareback. Ask the horse first: for ordinary horses
 * isSaddled is that same flag, so riding them without a saddle still slows you down.
 */
@Mixin(value = Util.class, remap = false)
public class BarebackSaddleMixin {
    @Inject(method = "isActuallyWearingASaddle", at = @At("HEAD"), cancellable = true, remap = false)
    private static void bth$askTheHorse(AbstractHorse horse, CallbackInfoReturnable<Boolean> cir) {
        if (horse.m_6254_()) { // isSaddled()
            cir.setReturnValue(true);
        }
    }
}
