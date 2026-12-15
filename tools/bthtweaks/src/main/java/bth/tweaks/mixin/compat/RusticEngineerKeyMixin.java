package bth.tweaks.mixin.compat;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rustic Engineer's key mappings send a packet to the server on every press, even on the title
 * screen or while a world is loading, which crashes in SimpleChannel.sendToServer. Only update the
 * key state when there is no connection or player.
 */
@Mixin(targets = {
    "net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings$1",
    "net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings$2",
    "net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings$3",
    "net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings$4",
    "net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings$5",
    "net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings$6",
}, remap = false)
public abstract class RusticEngineerKeyMixin extends KeyMapping {
    private static final Logger BTH$LOG = LogManager.getLogger("BTH-Tweaks");
    private static boolean bth$logged;

    @Shadow(remap = false) private boolean isDownOld;

    private RusticEngineerKeyMixin(String name, int key, String category) {
        super(name, key, category);
    }

    @Inject(method = "m_7249_", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$skipWithoutConnection(boolean down, CallbackInfo ci) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.m_91403_() == null || mc.f_91074_ == null) {
            if (!bth$logged) {
                bth$logged = true;
                BTH$LOG.info("Ignoring Rustic Engineer key presses while not in a world");
            }
            super.m_7249_(down);
            isDownOld = false;
            ci.cancel();
        }
    }
}
