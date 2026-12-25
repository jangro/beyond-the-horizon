package bth.tweaks.mixin.compat;

import bth.tweaks.util.Mounts;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Alex's Mobs Endergrade: a ridden endergrade only climbs or sinks by where the rider looks. Space also
 * climbs and sneak sinks, like the pack's other flying mounts (MountControls).
 */
@Mixin(targets = "com.github.alexthe666.alexsmobs.entity.EntityEndergrade", remap = false)
public abstract class EndergradeClimbMixin {
    @Inject(method = "m_274312_", at = @At("RETURN"), cancellable = true, remap = false)
    private void bth$climbWithKeys(Player rider, Vec3 delta, CallbackInfoReturnable<Vec3> cir) {
        int vertical = Mounts.verticalInput(rider);
        if (vertical != 0) {
            Vec3 input = cir.getReturnValue();
            cir.setReturnValue(new Vec3(input.f_82479_, vertical * 0.35, input.f_82481_));
        }
    }
}
