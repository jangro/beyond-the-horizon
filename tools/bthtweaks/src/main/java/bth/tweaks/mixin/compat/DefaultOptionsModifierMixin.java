package bth.tweaks.mixin.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Default Options applies a pack default key binding in two steps: first the modifier (Alt, Shift,
 * Ctrl) together with the binding's current key, then the key. Forge drops the modifier when the key
 * it is given is unbound, so a pack default like Alt+E on a key that is unbound out of the box (AE2's
 * wireless terminal) ends up as plain E. Set the key and the modifier together instead. By this point
 * Default Options has already stored the pack default modifier as the binding's default modifier.
 */
@Mixin(targets = "net.blay09.mods.defaultoptions.keys.KeyMappingDefaultsHandler", remap = false)
public class DefaultOptionsModifierMixin {
    @Redirect(method = "loadDefaults", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/client/KeyMapping;m_90848_(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"))
    private void bth$setKeyWithModifier(KeyMapping mapping, InputConstants.Key key) {
        mapping.setKeyModifierAndCode(mapping.getDefaultKeyModifier(), key);
    }
}
