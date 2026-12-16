package bth.tweaks.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A block entity's setChanged() tells its level about the change and updates comparators next to
 * it, which reads the neighbouring blocks. When a world generation feature places a block entity
 * into a neighbouring chunk that is already fully loaded (for example Sully's Mod petrified trees
 * placing suspicious gravel from a structure template), that block entity belongs to the real
 * ServerLevel, so this runs on a world generation thread and asks the server for neighbouring
 * chunks. The generation thread then waits for a chunk that can't finish while it holds the
 * generation step, and world generation stops for good (C2ME reports a stuck feature lane;
 * vanilla would hang the same way).
 *
 * Skip the notification when it comes from a thread other than the server thread. The chunk is
 * already marked for saving by the block placement itself, and comparator updates from world
 * generation have nothing to update.
 */
@Mixin(value = BlockEntity.class, remap = false)
public class BlockEntitySetChangedMixin {
    @Unique private static final Logger BTH$LOG = LogManager.getLogger("BTH-Tweaks");
    @Unique private static volatile boolean bth$logged;

    @Inject(method = "m_155232_", at = @At("HEAD"), cancellable = true, remap = false)
    private static void bth$skipOffThreadSetChanged(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel && !serverLevel.m_7654_().m_18695_()) {
            if (!bth$logged) {
                bth$logged = true;
                BTH$LOG.info("Skipping block entity change notification at {} from thread {} (off the server thread, usually world generation); logged once",
                    pos, Thread.currentThread().getName());
            }
            ci.cancel();
        }
    }
}
