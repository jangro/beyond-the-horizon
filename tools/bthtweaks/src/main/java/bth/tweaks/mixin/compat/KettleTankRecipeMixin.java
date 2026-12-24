package bth.tweaks.mixin.compat;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import umpaz.farmersrespite.common.block.entity.KettleBlockEntity;

/**
 * Farmer's Respite's kettle only searches for a new brewing recipe when its two ingredient slots
 * change, not when its liquid changes. Putting tea leaves in before the water (or refilling with
 * water after a brew) left the kettle idle with everything it needs, until the leaves were taken out
 * and put back. Search again whenever the kettle's tank changes too.
 */
@Mixin(targets = "umpaz.farmersrespite.common.block.entity.KettleBlockEntity$2", remap = false)
public abstract class KettleTankRecipeMixin {
    @Shadow(remap = false)
    @Final
    KettleBlockEntity this$0;

    @Inject(method = "onContentsChanged", at = @At("HEAD"), remap = false)
    private void bth$recheckRecipe(CallbackInfo ci) {
        ((KettleAccessor) this$0).bth$setCheckNewRecipe(true);
    }
}
