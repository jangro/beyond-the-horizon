package bth.tweaks.mixin.compat;

import bth.tweaks.compat.mapmarkers.HiddenMarkersButton;
import bth.tweaks.compat.mapmarkers.MapMarkersConfig;
import bth.tweaks.compat.mapmarkers.MarkerStore;
import dev.ftb.mods.ftbchunks.client.gui.LargeMapScreen;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the "hidden map markers" toggle (BTH Tweaks' paper-map markers, see MapMarkersClient) to the
 * FTB Chunks large map, in its left button column under the clear-deathpoints button.
 */
@Mixin(value = LargeMapScreen.class, remap = false)
public abstract class FtbLargeMapMarkersButtonMixin {
    @Unique
    private HiddenMarkersButton bth$hiddenMarkersButton;

    /** Hidden markers start out hidden every time the map is opened. */
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void bth$resetShowHidden(CallbackInfo ci) {
        if (ModList.get().isLoaded("moonlight")) MarkerStore.setShowHidden(false);
    }

    @Inject(method = "addWidgets", at = @At("TAIL"), remap = false)
    private void bth$addHiddenMarkersButton(CallbackInfo ci) {
        bth$hiddenMarkersButton = null;
        // The marker feature (and its config) only exists with Moonlight installed.
        if (!ModList.get().isLoaded("moonlight") || !MapMarkersConfig.ENABLED.get()) return;
        LargeMapScreen self = (LargeMapScreen) (Object) this;
        bth$hiddenMarkersButton = new HiddenMarkersButton(self);
        self.add(bth$hiddenMarkersButton);
    }

    @Inject(method = "alignWidgets", at = @At("TAIL"), remap = false)
    private void bth$alignHiddenMarkersButton(CallbackInfo ci) {
        if (bth$hiddenMarkersButton != null) bth$hiddenMarkersButton.setPosAndSize(1, 91, 16, 16);
    }
}
