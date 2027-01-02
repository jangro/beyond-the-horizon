package bth.tweaks.mixin.compat;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Rustic Engineer copies the stacks in both hands, NBT and all, twice every player tick on both
 * the client and the server, to look for its Timber Cutter's animation. Only a Timber Cutter copy
 * is ever used (its tag is read); for anything else the copy is thrown away, but holding an item
 * with a lot of NBT, such as a Create minecart contraption, made it cost a large part of every
 * tick. Copy only Timber Cutters, so their handling stays exactly as before.
 */
@Mixin(targets = "net.mcreator.rusticengineer.init.ItemAnimationFactory", remap = false)
public class RusticEngineerHeldCopyMixin {
    private static final Class<?> BTH$TIMBER_CUTTER = bth$timberCutterClass();

    private static Class<?> bth$timberCutterClass() {
        try {
            return Class.forName("net.mcreator.rusticengineer.item.TimberCutterItem", false,
                ItemStack.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    @Redirect(
        method = "animatedItems",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41777_()Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private static ItemStack bth$copyOnlyTimberCutters(ItemStack stack) {
        return BTH$TIMBER_CUTTER == null || BTH$TIMBER_CUTTER.isInstance(stack.m_41720_()) ? stack.m_41777_() : stack;
    }
}
