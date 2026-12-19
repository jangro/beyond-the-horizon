package bth.tweaks.mixin.compat;

import bth.tweaks.compat.WandsCompat;
import net.minecraft.world.item.ItemStack;
import net.nicguzzo.wands.wand.WandProps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The server only copies the wand settings it knows; also copy BTH Tweaks' backpack toggle. */
@Mixin(value = WandProps.class, remap = false)
public abstract class WandsCopyPropsMixin {
    @Inject(method = "copyProps", remap = false, at = @At("TAIL"))
    private static void bth$copyBackpackToggle(ItemStack from, ItemStack to, CallbackInfo ci) {
        WandsCompat.copy(from, to);
    }
}
