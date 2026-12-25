package bth.tweaks.mixin.compat;

import bth.tweaks.util.Mounts;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dragon Mounts: Legacy: sneaking also makes a ridden dragon descend, like Immersive Aircraft.
 * The only key check in getRiddenInput is the mod's own descent key, which still works too. This
 * runs on the rider's client, where the mod computes flight input. Only on servers with BTH Tweaks'
 * mount controls: elsewhere sneaking still dismounts. See bth.tweaks.compat.MountControls.
 */
@Mixin(targets = "com.github.kay9.dragonmounts.dragon.TameableDragon", remap = false)
public abstract class DragonSneakDescendMixin {
    @Redirect(method = "m_274312_",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;m_90857_()Z"),
        require = 0, remap = false)
    private boolean bth$sneakDescends(KeyMapping descentKey, Player rider, Vec3 input) {
        return descentKey.m_90857_() || (rider.m_6144_() && Mounts.serverHasControls);
    }
}
