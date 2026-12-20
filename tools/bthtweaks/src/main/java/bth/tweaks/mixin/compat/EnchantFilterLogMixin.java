package bth.tweaks.mixin.compat;

import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Enchant Filter 1.0.0 logs "[EnchantFilter] onAnvil fired" at INFO on every anvil update, ignoring
 * its own debugLogging option. Anvil updates happen constantly (several mods compute anvil results),
 * which filled the log with hundreds of thousands of lines. Drop that one line.
 */
@Mixin(targets = "com.mammer.enchantfilter.events.EnchantingAndAnvilHandler", remap = false)
public class EnchantFilterLogMixin {
    @Redirect(method = "onAnvil", remap = false,
        at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;)V", remap = false))
    private static void bth$noAnvilLog(Logger logger, String message) {
    }
}
