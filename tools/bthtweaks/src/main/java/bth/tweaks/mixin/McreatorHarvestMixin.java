package bth.tweaks.mixin;

import bth.tweaks.util.McreatorHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets non-pickaxe mining tools harvest Enlightened End blocks; see {@link McreatorHarvest}. */
@Mixin(value = ServerPlayerGameMode.class, remap = false)
public class McreatorHarvestMixin {
    @Redirect(method = "m_9280_", remap = false, // destroyBlock
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraft/world/level/block/state/BlockState;canHarvestBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Z"))
    private boolean bth$canHarvest(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        return McreatorHarvest.canHarvest(state, level, pos, player);
    }
}
