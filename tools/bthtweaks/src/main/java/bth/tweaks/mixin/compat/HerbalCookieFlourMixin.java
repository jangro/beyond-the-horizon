package bth.tweaks.mixin.compat;

import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * BTH food recipes use wheat flour instead of wheat. Cosmopolitan's herbal cookie is a coded
 * recipe that checks for wheat directly, so KubeJS can't change it: accept #forge:flour/wheat in
 * the wheat slots instead.
 */
@Mixin(targets = "com.gumillea.cosmopolitan.core.misc.recipes.HerbalCookieRecipe", remap = false)
public class HerbalCookieFlourMixin {
    private static final TagKey<Item> BTH$WHEAT_FLOUR =
        ItemTags.create(new ResourceLocation("forge", "flour/wheat"));

    @Redirect(method = "matches", remap = false, require = 2,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z", remap = false))
    private boolean bth$flourInsteadOfWheat(ItemStack stack, Item item) {
        return item == Items.f_42405_ ? stack.m_204117_(BTH$WHEAT_FLOUR) : stack.m_150930_(item);
    }
}
