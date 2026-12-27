package bth.tweaks.mixin.compat;

import bth.tweaks.compat.SolValheimCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.feeding.FeedingUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the Sophisticated Backpacks / Storage feeding upgrades work with Spice of Life: Valheim
 * Edition. The upgrade decides when to feed from the vanilla hunger bar, which Spice of Life does
 * not use, so it effectively only fed the player when hurt. With Spice of Life loaded:
 * <ul>
 *   <li>a food is only eaten when Spice of Life has a free slot for it, or one with less than a
 *       minute left, including foods vanilla lets you eat at any time (chorus fruit, golden apples);</li>
 *   <li>"Feed immediately when hurt" (the default, and the basic upgrade): feed only when hurt;</li>
 *   <li>"Do not consider health" (advanced upgrade): feed whenever a food slot is free.</li>
 * </ul>
 * The hunger level setting has no effect.
 */
@Mixin(value = FeedingUpgradeWrapper.class, remap = false)
public abstract class SophisticatedFeedingMixin {
    @Shadow(remap = false)
    private boolean tryFeedingFoodFromStorage(Level level, int hungerLevel, Player player) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    public abstract boolean shouldFeedImmediatelyWhenHurt();

    /** Ignore the vanilla hunger bar. Returning true means "fed", so the upgrade retries soon. */
    @Inject(method = "feedPlayerAndGetHungry", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$feedWithSpiceOfLife(Player player, Level level, CallbackInfoReturnable<Boolean> cir) {
        if (SolValheimCompat.isLoaded()) {
            // hungerLevel > 0 lets the "when hurt" branch run; its value is otherwise unused below.
            cir.setReturnValue(this.tryFeedingFoodFromStorage(level, 20, player));
        }
    }

    /** Skip foods that have no free or nearly expired slot. */
    @Inject(method = "tryFeedingStack", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$onlyFoodWithFreeSlot(Level level, int hungerLevel, Player player, Integer slot, ItemStack stack,
                                          ITrackedContentsItemHandler inventory, CallbackInfoReturnable<Boolean> cir) {
        if (SolValheimCompat.isLoaded() && stack.m_41614_() && !SolValheimCompat.shouldAutoFeed(player, stack.m_41720_())) {
            cir.setReturnValue(false);
        }
    }

    /** Without "feed when hurt", feed whenever a food slot is free (checked in tryFeedingStack). */
    @Inject(method = "isHungryEnoughForFood", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$hungryWhenNotHurtMode(int hungerLevel, ItemStack stack, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (SolValheimCompat.isLoaded()) {
            cir.setReturnValue(!this.shouldFeedImmediatelyWhenHurt());
        }
    }
}
