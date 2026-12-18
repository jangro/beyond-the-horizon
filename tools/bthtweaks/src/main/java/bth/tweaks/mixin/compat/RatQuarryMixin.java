package bth.tweaks.mixin.compat;

import bth.tweaks.util.RatGiveUp;
import com.github.alexthe666.rats.server.entity.ai.goal.harvest.BaseRatHarvestGoal;
import com.github.alexthe666.rats.server.entity.ai.goal.harvest.RatQuarryGoal;
import com.github.alexthe666.rats.server.entity.rat.TamedRat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rats' quarry rats stop working when they can't reach the block they picked
 * (https://github.com/AlexModGuy/Rats/issues/945): they only mine once they stop moving, keep
 * walking at a block they can't get to, and never give up. Give up after 20 seconds without
 * mining and leave that block alone for 5 minutes, like the lumberjack fix.
 */
@Mixin(value = RatQuarryGoal.class, remap = false)
public abstract class RatQuarryMixin {
    @Shadow @Final private TamedRat rat;
    @Shadow private int breakingTime;
    @Unique private int bth$idleTicks;
    @Unique private final Map<BlockPos, Long> bth$skipped = new HashMap<>();

    @Shadow
    private boolean canMineBlock(BlockPos pos) {
        throw new AssertionError();
    }

    @Redirect(method = "resetTarget", remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lcom/github/alexthe666/rats/server/entity/ai/goal/harvest/RatQuarryGoal;canMineBlock(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean bth$skipGivenUp(RatQuarryGoal goal, BlockPos pos) {
        return !RatGiveUp.isSkipped(this.bth$skipped, this.rat.m_9236_(), pos) && this.canMineBlock(pos);
    }

    @Inject(method = "m_8037_", at = @At("TAIL"), remap = false) // tick
    private void bth$giveUpWhenStuck(CallbackInfo ci) {
        BaseRatHarvestGoal goal = (BaseRatHarvestGoal) (Object) this;
        BlockPos target = goal.getTargetBlock();
        if (target == null || this.breakingTime > 0) {
            this.bth$idleTicks = 0;
        } else if (++this.bth$idleTicks >= RatGiveUp.GIVE_UP_TICKS) {
            RatGiveUp.skip(this.bth$skipped, this.rat.m_9236_(), target);
            goal.setTargetBlock(null); // canContinueToUse is false now, so the goal stops
            this.bth$idleTicks = 0;
        }
    }
}
