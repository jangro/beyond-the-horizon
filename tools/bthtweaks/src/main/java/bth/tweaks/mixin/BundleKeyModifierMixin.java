package bth.tweaks.mixin;

import bth.tweaks.util.KeybindBundles;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keybind Bundles presses a key binding for the player by swapping in a stand-in key, but leaves the
 * binding's modifier in place. Forge's isDown() also requires that modifier (Alt, Shift, Ctrl) to be
 * physically held, so a binding like Alt+W picked from a bundle's radial menu never counts as down,
 * and mods that check isDown() (Lightman's Currency wallet) ignore it. While Keybind Bundles is
 * pressing a binding, only check its conflict context, not its modifier.
 */
@Mixin(value = KeyMapping.class, remap = false)
public abstract class BundleKeyModifierMixin {
    @Shadow(remap = false)
    private boolean f_90817_; // isDown

    @Inject(method = "m_90857_", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$bundlePressIgnoresModifier(CallbackInfoReturnable<Boolean> cir) {
        KeyMapping self = (KeyMapping) (Object) this;
        if (f_90817_ && KeybindBundles.isPressing(self)) {
            cir.setReturnValue(self.getKeyConflictContext().isActive());
        }
    }
}
