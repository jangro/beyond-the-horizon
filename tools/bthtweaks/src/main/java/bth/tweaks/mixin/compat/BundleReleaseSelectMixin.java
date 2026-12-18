package bth.tweaks.mixin.compat;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keybind Bundles' radial menu stays open while the bundle key is held, but only fires an entry on
 * a left click. Also fire the entry under the mouse when the key is released, unless an entry was
 * already clicked while the menu was open. Releasing in the middle of the menu still does nothing,
 * since the click handler ignores the centre.
 */
@Mixin(targets = "com.matyrobbrt.keybindbundles.render.KeybindSelectionOverlay", remap = false)
public abstract class BundleReleaseSelectMixin {
    @Unique
    private boolean bth$clicked;

    @Shadow(remap = false)
    public abstract void mouseClick(double mouseX, double mouseY, int button, int action);

    @Inject(method = "open", at = @At("HEAD"), remap = false)
    private void bth$resetClicked(CallbackInfo ci) {
        bth$clicked = false;
    }

    @Inject(method = "mouseClick", at = @At("HEAD"), remap = false)
    private void bth$noteClick(double mouseX, double mouseY, int button, int action, CallbackInfo ci) {
        if (button == 0 && action == 1) {
            bth$clicked = true;
        }
    }

    @Inject(method = "close", at = @At("HEAD"), remap = false)
    private void bth$selectOnRelease(CallbackInfo ci) {
        if (bth$clicked) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        Window window = mc.m_91268_();
        double x = mc.f_91067_.m_91589_() * window.m_85445_() / window.m_85443_();
        double y = mc.f_91067_.m_91594_() * window.m_85446_() / window.m_85444_();
        mouseClick(x, y, 0, 1); // left button pressed: fires the entry under the mouse
    }
}
