package bth.tweaks.compat;

import bth.tweaks.mixin.LivingEntityAccessor;
import bth.tweaks.util.Mounts;
import com.github.kay9.dragonmounts.DMLConfig;
import com.github.kay9.dragonmounts.client.KeyMappings;
import net.minecraft.world.entity.player.Player;

/** Client side: Dragon Mounts' settings and keys for DragonFreeLookMixin. Only used when riding a dragon. */
public final class DragonFlight {
    private DragonFlight() {}

    /** Off by default in the pack; F7 toggles it. */
    public static boolean freeLook() {
        return !DMLConfig.cameraDrivenFlight();
    }

    /** +1 up, -1 down: jump, and the mod's descent key or sneak (see DragonSneakDescendMixin). */
    public static int vertical(Player driver) {
        if (((LivingEntityAccessor) driver).bth$isJumping()) {
            return 1;
        }
        return KeyMappings.FLIGHT_DESCENT_KEY.m_90857_() || (driver.m_6144_() && Mounts.serverHasControls) ? -1 : 0;
    }
}
