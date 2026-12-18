package bth.tweaks.mixin.compat;

import bth.tweaks.util.RatGiveUp;
import com.github.alexthe666.rats.server.entity.ai.goal.harvest.BaseRatHarvestGoal;
import com.github.alexthe666.rats.server.entity.rat.DiggingRat;
import com.github.alexthe666.rats.server.entity.rat.TamedRat;
import com.github.alexthe666.rats.server.misc.RatUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rats' lumberjack rats stop working until you push them or open their menu
 * (https://github.com/AlexModGuy/Rats/issues/818). The rat picks the first tree in its area that
 * any path leads towards, even a path that ends short of the tree, then walks at it until it is
 * close enough to chop, with no time limit. A tree it can't reach holds it forever, and since the
 * search always runs in the same order it would pick that tree again anyway.
 * Only pick trees the path actually reaches, give up after 20 seconds without chopping, and leave
 * a given-up tree alone for 5 minutes so the rat moves on to the next one.
 */
@Mixin(targets = "com.github.alexthe666.rats.server.entity.ai.goal.harvest.RatHarvestTreesGoal", remap = false)
public abstract class RatLumberjackMixin {
    @Shadow @Final private TamedRat rat;
    @Shadow private int breakingTime;
    @Unique private int bth$idleTicks;
    @Unique private final Map<BlockPos, Long> bth$skipped = new HashMap<>();

    @Redirect(method = "resetTarget", remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_7864_(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/pathfinder/Path;"))
    private Path bth$onlyReachable(PathNavigation navigation, BlockPos pos, int accuracy) {
        Path path = navigation.m_7864_(pos, accuracy); // createPath
        return path != null && path.m_77403_() ? path : null; // canReach
    }

    @Redirect(method = "resetTarget", remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lcom/github/alexthe666/rats/server/misc/RatUtils;canRatBreakBlock(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/github/alexthe666/rats/server/entity/rat/DiggingRat;)Z"))
    private boolean bth$skipGivenUp(Level level, BlockPos pos, DiggingRat digger) {
        return !RatGiveUp.isSkipped(this.bth$skipped, level, pos) && RatUtils.canRatBreakBlock(level, pos, digger);
    }

    @Inject(method = "m_8056_", at = @At("HEAD"), remap = false) // start
    private void bth$startWork(CallbackInfo ci) {
        this.bth$idleTicks = 0;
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
