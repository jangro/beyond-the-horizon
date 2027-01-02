package bth.tweaks.mixin.compat;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Enlightened End checks every inventory slot for radioactive items on every player tick, on both
 * the client and the server, and copies each stack first, NBT and all. The copy is only read (its
 * item tags and count), but an item with a lot of NBT, such as a Create minecart contraption, which
 * holds the whole contraption, made that copy cost a large part of every tick. Check the stack
 * itself instead.
 */
@Mixin(targets = "net.mcreator.enlightened_end.procedures.RadioactiveItemsProcedure", remap = false)
public class EnlightenedEndRadioactiveCopyMixin {
    @Redirect(
        method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41777_()Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private static ItemStack bth$checkWithoutCopy(ItemStack stack) {
        return stack;
    }
}
