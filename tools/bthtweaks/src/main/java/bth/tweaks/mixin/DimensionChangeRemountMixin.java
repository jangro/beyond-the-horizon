package bth.tweaks.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Riding a mount out of the bottom of the Aether brings both to the Overworld and puts the rider back on, but a
 * sneaking player can't mount anything. Sneak is what flies a mount down, so riders were dropped from the sky.
 * While a player is changing dimension only a mod can put them on a mount, so sneaking doesn't count then.
 */
@Mixin(Entity.class)
abstract class DimensionChangeRemountMixin {
    @Shadow(remap = false)
    protected int f_19851_;

    @Inject(method = "m_7341_(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void bthtweaks$remountWhileSneaking(Entity vehicle, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player && player.m_8958_() && f_19851_ <= 0) {
            cir.setReturnValue(true);
        }
    }
}
