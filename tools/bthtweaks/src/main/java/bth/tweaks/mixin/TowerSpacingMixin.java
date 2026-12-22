package bth.tweaks.mixin;

import bth.tweaks.util.TowerSpacing;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ancient Towers: keep them about {@code TowerSpacing.MIN_DISTANCE} blocks apart along mountain
 * ranges and off steep ground. findValidGenerationPoint is what world generation, /locate and
 * structure maps all use to decide whether a structure starts in a chunk.
 */
@Mixin(value = Structure.class, remap = false)
public abstract class TowerSpacingMixin {
    @Inject(method = "m_262864_", at = @At("RETURN"), cancellable = true, remap = false) // findValidGenerationPoint
    private void bth$towerSpacing(Structure.GenerationContext ctx,
                                  CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
        Optional<Structure.GenerationStub> result = cir.getReturnValue();
        Optional<Structure.GenerationStub> filtered = TowerSpacing.filter((Structure) (Object) this, ctx, result);
        if (filtered != result) {
            cir.setReturnValue(filtered);
        }
    }
}
