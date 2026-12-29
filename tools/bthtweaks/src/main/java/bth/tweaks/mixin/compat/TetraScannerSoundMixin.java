package bth.tweaks.mixin.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.items.modular.impl.holo.gui.scan.ScannerSound;

/**
 * Tetra starts the holosphere scanner's looping sound once and then only changes its volume. Minecraft stops all
 * sounds when the world changes, and Tetra resets its sound with events that only fire on the server side. On a
 * dedicated server the scanner was silent from the first dimension change or rejoin until the game was restarted.
 * Start the sound again when it's no longer playing.
 */
@Mixin(value = ScannerSound.class, remap = false)
public abstract class TetraScannerSoundMixin {
    @Shadow @Final private Minecraft mc;
    @Shadow private boolean hasStarted;

    @Inject(method = "activate", at = @At("HEAD"))
    private void bthtweaks$restartStoppedSound(CallbackInfo ci) {
        // SoundManager.isActive
        if (hasStarted && !mc.m_91106_().m_120403_((SoundInstance) (Object) this)) {
            hasStarted = false;
        }
    }
}
