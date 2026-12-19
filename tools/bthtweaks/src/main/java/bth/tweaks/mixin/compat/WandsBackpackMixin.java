package bth.tweaks.mixin.compat;

import bth.tweaks.compat.WandsCompat;
import net.minecraft.world.item.ItemStack;
import net.nicguzzo.wands.wand.InventoryManager;
import net.nicguzzo.wands.wand.Wand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Building Wands puts mined items into a carried shulker box or magic bag, then into Sophisticated
 * Backpacks, and drops the rest. For wands with "Mined items to backpack" turned off, items go into
 * the player's inventory before the backpacks, so the backpacks only take what doesn't fit.
 */
@Mixin(value = InventoryManager.class, remap = false)
public abstract class WandsBackpackMixin {
    @Shadow private int blocks_sent_to_inv;

    @Inject(method = "place_into", remap = false, cancellable = true,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/nicguzzo/wands/wand/InventoryManager;backpacks(Lnet/nicguzzo/wands/wand/Wand;)Ljava/util/List;"))
    private void bth$inventoryFirst(Wand wand, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (wand.player == null || !WandsCompat.inventoryFirst(wand.wand_stack)) {
            return;
        }
        int before = stack.m_41613_(); // getCount
        wand.player.m_150109_().m_36054_(stack); // getInventory().add: shrinks the stack by what fit
        blocks_sent_to_inv += before - stack.m_41613_();
        if (stack.m_41619_()) { // isEmpty
            cir.setReturnValue(true);
        }
    }
}
