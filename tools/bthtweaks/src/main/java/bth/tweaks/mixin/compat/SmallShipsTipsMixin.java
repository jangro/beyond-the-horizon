package bth.tweaks.mixin.compat;

import bth.tweaks.compat.MountTips;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Small Ships lists its controls when you board, but not how to get off; BTH Tweaks' own mount tips
 * (MountTips) stay out of the way of that list, so add the dismount line to it.
 */
@Mixin(targets = "com.talhanation.smallships.client.ShipTipHandler", remap = false)
public abstract class SmallShipsTipsMixin {
    @Inject(method = "getTips", at = @At("RETURN"), remap = false)
    private static void bth$addDismountTip(CallbackInfoReturnable<List<Component>> cir) {
        cir.getReturnValue().add(MountTips.smallShipDismountTip());
    }
}
