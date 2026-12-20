package bth.tweaks.mixin.compat;

import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Shows wheat flour instead of wheat in JEI's herbal cookie recipes (see HerbalCookieFlourMixin). */
@Mixin(targets = "com.gumillea.cosmopolitan.core.util.jei.HerbalCookieRecipeMaker", remap = false)
public class HerbalCookieJeiFlourMixin {
    private static final TagKey<Item> BTH$WHEAT_FLOUR =
        ItemTags.create(new ResourceLocation("forge", "flour/wheat"));

    @Redirect(method = "createRecipes", remap = false,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Ingredient;m_43929_([Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/crafting/Ingredient;", remap = false))
    private static Ingredient bth$flourInsteadOfWheat(ItemLike[] items) {
        if (items.length == 1 && items[0] == Items.f_42405_) {
            return Ingredient.m_204132_(BTH$WHEAT_FLOUR);
        }
        return Ingredient.m_43929_(items);
    }
}
