package bth.tweaks.mixin.compat;

import bth.tweaks.util.Mounts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Alex's Caves: the Subterranodon and Submarine descend on the sprint key. Sneak descends too, like
 * the pack's other flying mounts (MountControls). All their key checks go through ClientProxy.isKeyDown;
 * key type 1 is "descend".
 */
@Mixin(targets = "com.github.alexmodguy.alexscaves.client.ClientProxy", remap = false)
public abstract class AlexsCavesSneakDescendMixin {
    @Inject(method = "isKeyDown", at = @At("RETURN"), cancellable = true, remap = false)
    private void bth$sneakDescends(int keyType, CallbackInfoReturnable<Boolean> cir) {
        if (keyType != 1 || cir.getReturnValueZ()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player != null && mc.f_91066_.f_92090_.m_90857_() && Mounts.isFlyer(player.m_20202_())
                && Mounts.controlsActive(player)) {
            cir.setReturnValue(true);
        }
    }
}
