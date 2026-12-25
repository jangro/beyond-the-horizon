package bth.tweaks.mixin.compat;

import bth.tweaks.util.Mounts;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Happy Ghast backport: a ridden ghast only climbs or sinks by where the rider looks while moving
 * forward. Space also climbs and sneak sinks, like the pack's other flying mounts (MountControls).
 * Runs on the rider's client, which moves the ghast.
 */
@Mixin(targets = "com.kleiders.driedghast.entity.HappyGhastEntity", remap = false)
public abstract class HappyGhastClimbMixin {
    @ModifyArg(method = "m_7023_", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = false,
            target = "Lnet/minecraft/world/entity/PathfinderMob;m_7023_(Lnet/minecraft/world/phys/Vec3;)V"))
    private Vec3 bth$climbWithKeys(Vec3 input) {
        Entity self = (Entity) (Object) this;
        int vertical = Mounts.verticalInput(self.m_146895_());
        return vertical == 0 ? input : new Vec3(input.f_82479_, vertical * 0.75, input.f_82481_);
    }
}
