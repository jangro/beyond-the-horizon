package bth.tweaks.mixin.compat;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.BhBreedHorse;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * With Galosphere installed, Icy's Better Horses also looks for a banner attached to a horse's
 * sterling armor, through an interface that only newer Galosphere versions have. The pack stays on
 * Galosphere 1.4.1, where rendering any horse that wears armor but no banner crashes with a
 * NoClassDefFoundError. When the interface is missing, only use the horse's own banner slot, like
 * Better Horses does without Galosphere.
 */
@Mixin(targets = "icy.betterhorses.net.client.render.BhSterlingBannerLayer", remap = false)
public class HorseBannerLayerMixin {
    private static final boolean BTH$HAS_STERLING_ATTACHABLE = bth$hasSterlingAttachable();

    private static boolean bth$hasSterlingAttachable() {
        try {
            Class.forName("net.orcinus.galosphere.api.SterlingAttachable", false, IHorseData.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @Inject(method = "banner", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$ownBannerOnly(BhBreedHorse horse, ItemStack armor, CallbackInfoReturnable<ItemStack> cir) {
        if (!BTH$HAS_STERLING_ATTACHABLE) {
            cir.setReturnValue(IHorseData.of(horse).bh_getBanner());
        }
    }
}
