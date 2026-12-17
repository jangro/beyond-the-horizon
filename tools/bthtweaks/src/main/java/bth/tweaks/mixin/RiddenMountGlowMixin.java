package bth.tweaks.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Iron's Spells outlines your own summons (client option ownedSummonsGlow), which helps find them
 * in a fight but puts an outline around your view while you ride a summoned steed. Hide the outline
 * of the mount you are riding, unless it really has the Glowing effect.
 *
 * Iron's Spells adds its outline at the RETURN of shouldEntityAppearGlowing and ends the method
 * there, so this injection has to run before it: a lower priority applies this mixin first, which
 * puts its callback in front of Iron's.
 */
@Mixin(value = Minecraft.class, priority = 900, remap = false)
public class RiddenMountGlowMixin {
    @Inject(method = "m_91314_", at = @At("RETURN"), cancellable = true, remap = false)
    private void bth$noOutlineOnOwnMount(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.f_91074_ != null && entity == mc.f_91074_.m_20202_() && !entity.m_142038_()) {
            cir.setReturnValue(false);
        }
    }
}
