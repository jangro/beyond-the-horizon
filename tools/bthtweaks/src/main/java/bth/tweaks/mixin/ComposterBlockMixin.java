package bth.tweaks.mixin;

import bth.tweaks.util.SynchronizedCompostMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraft.world.level.block.ComposterBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Creates ComposterBlock.COMPOSTABLES as a {@link SynchronizedCompostMap}; see there for why. */
@Mixin(value = ComposterBlock.class, remap = false)
public class ComposterBlockMixin {
    @Redirect(method = "<clinit>", remap = false,
        at = @At(value = "NEW", target = "it/unimi/dsi/fastutil/objects/Object2FloatOpenHashMap"))
    private static Object2FloatOpenHashMap<?> bth$synchronizedCompostables() {
        return new SynchronizedCompostMap<>();
    }
}
