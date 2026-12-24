package bth.tweaks.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * On macOS, vanilla turns Ctrl+left click into a right click (one-button mouse emulation). Players
 * who sneak on Ctrl (or Caps Lock mapped to Ctrl) then place or use things when they meant to
 * attack or break. The Minecraft.ON_OSX read in onPress only guards that emulation, so report
 * "not macOS" there and Ctrl+left click stays a left click.
 */
@Mixin(value = MouseHandler.class, remap = false)
public abstract class MacCtrlClickMixin {
    @Redirect(method = "m_91530_",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_91002_:Z", opcode = 178 /* GETSTATIC */),
        remap = false)
    private boolean bth$noCtrlClickRightClick() {
        return false;
    }
}
