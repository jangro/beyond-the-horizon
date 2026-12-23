package bth.tweaks.mixin.compat;

import bth.tweaks.util.SpawnerLight;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Iron's Spells backports 1.21 trial spawners, but checks each spawn with the mob's normal spawn
 * rules as MOB_SUMMONED. In 1.20.1 that means monsters need block light 0, so spawners in lit
 * rooms (the Ice Spider Den's) never spawn anything. In 1.21 trial spawner spawns ignore light
 * and count as spawner spawns (no valid-floor check, Strays need no sky); do the same here.
 *
 * <p>Optional on purpose (require = 0, and the compat config isn't required): if Iron's Spells
 * fixes this itself by moving, renaming or replacing this check, the redirect simply doesn't
 * apply and their code runs as is. If the call stays, forcing a light-independent spawner check
 * is exactly the 1.21 behaviour, so it can't fight a fix that keeps it.
 */
@Mixin(targets = "io.redspace.ironsspellbooks.api.backwards_compat.blocks.trial_spawner.spawning.TrialSpawner", remap = false)
public class IronsTrialSpawnerMixin {
    @Redirect(method = "spawnMob", remap = false, require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/SpawnPlacements;m_217074_(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z", remap = false))
    private boolean bth$spawnLikeATrialSpawner(EntityType<?> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                              BlockPos pos, RandomSource random) {
        SpawnerLight.set(true);
        try {
            return SpawnPlacements.m_217074_(type, level, MobSpawnType.SPAWNER, pos, random); // checkSpawnRules
        } finally {
            SpawnerLight.set(false);
        }
    }
}
