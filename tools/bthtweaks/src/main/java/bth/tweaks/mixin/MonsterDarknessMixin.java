package bth.tweaks.mixin;

import bth.tweaks.util.SpawnerLight;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Monster.isDarkEnoughToSpawn passes for trial spawner spawns; see {@link SpawnerLight}. */
@Mixin(value = Monster.class, remap = false)
public class MonsterDarknessMixin {
    @Inject(method = "m_219009_", at = @At("HEAD"), cancellable = true, remap = false) // isDarkEnoughToSpawn
    private static void bth$trialSpawnerIgnoresLight(ServerLevelAccessor level, BlockPos pos, RandomSource random,
                                                     CallbackInfoReturnable<Boolean> cir) {
        if (SpawnerLight.ignored()) {
            cir.setReturnValue(true);
        }
    }
}
