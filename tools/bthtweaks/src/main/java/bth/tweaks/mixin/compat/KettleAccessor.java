package bth.tweaks.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import umpaz.farmersrespite.common.block.entity.KettleBlockEntity;

@Mixin(value = KettleBlockEntity.class, remap = false)
public interface KettleAccessor {
    @Accessor(value = "checkNewRecipe", remap = false)
    void bth$setCheckNewRecipe(boolean check);
}
