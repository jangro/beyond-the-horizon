package bth.tweaks.mixin.compat;

import bth.tweaks.compat.WandsCompat;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.nicguzzo.wands.client.gui.CycleToggle;
import net.nicguzzo.wands.client.gui.Section;
import net.nicguzzo.wands.client.gui.Wdgt;
import net.nicguzzo.wands.client.screens.WandScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds "Mined items to backpack" under "Access magic bags" in the wand menu's Backpack section. */
@Mixin(value = WandScreen.class, remap = false)
public abstract class WandScreenBackpackMixin {
    @Shadow CycleToggle<Boolean> backpackMagicBagsToggle;
    @Shadow boolean backpackExpanded;
    @Shadow private ItemStack getPlayerHeldWand() { throw new AssertionError(); }
    @Shadow private void syncWand(ItemStack wand) { throw new AssertionError(); }

    @Unique private CycleToggle<Boolean> bth$minedToBackpack;

    @Inject(method = "createToolsSection", remap = false, at = @At("RETURN"))
    private void bth$addToggle(CallbackInfoReturnable<Section> cir) {
        if (backpackMagicBagsToggle == null) {
            return; // no Sophisticated Backpacks: the Backpack section isn't there
        }
        CycleToggle<Boolean> toggle = CycleToggle.ofBoolean(
                Component.m_237113_("Mined items to backpack"), // literal
                () -> !WandsCompat.inventoryFirst(getPlayerHeldWand()),
                toBackpack -> {
                    ItemStack wand = getPlayerHeldWand();
                    if (wand != null && !wand.m_41619_()) { // isEmpty
                        WandsCompat.setInventoryFirst(wand, !toBackpack);
                        syncWand(wand);
                    }
                });
        toggle.width = backpackMagicBagsToggle.width;
        toggle.withTooltip(Component.m_237113_("Mined items to backpack"),
                Component.m_237113_("On: blocks mined with this wand go into your Sophisticated Backpack.\nOff: they go into your inventory; the backpack only takes what doesn't fit."));
        toggle.visible = backpackExpanded;
        List<Wdgt> children = cir.getReturnValue().getChildren();
        int at = children.indexOf(backpackMagicBagsToggle);
        if (at >= 0) {
            children.add(at + 1, toggle);
        } else {
            cir.getReturnValue().add(toggle);
        }
        bth$minedToBackpack = toggle;
    }

    @Inject(method = "updateBackpackWidgets", remap = false, at = @At("TAIL"))
    private void bth$updateToggle(CallbackInfo ci) {
        if (bth$minedToBackpack != null) {
            bth$minedToBackpack.visible = backpackExpanded;
        }
    }
}
