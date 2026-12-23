package bth.tweaks;

import bth.tweaks.compat.AlexsCavesCompat;
import bth.tweaks.compat.DesertTemplesCompat;
import bth.tweaks.compat.LightmansCurrencyCompat;
import bth.tweaks.compat.NomadicTentsCompat;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** Pack-specific fixes and tweaks for Beyond the Horizon; most logic lives in the mixins. */
@Mod("bthtweaks")
public class BthTweaks {
    public BthTweaks() {
        if (ModList.get().isLoaded("alexscaves")) {
            MinecraftForge.EVENT_BUS.addListener(AlexsCavesCompat::onLevelLoad);
        }
        if (ModList.get().isLoaded("betterdeserttemples")) {
            MinecraftForge.EVENT_BUS.addListener(DesertTemplesCompat::onEntityLeave);
        }
        if (ModList.get().isLoaded("lightmanscurrency")) {
            // Must run before Lightman's own pickup handler (normal priority).
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, LightmansCurrencyCompat::onItemPickup);
        }
        if (ModList.get().isLoaded("nomadictents")) {
            MinecraftForge.EVENT_BUS.addListener(NomadicTentsCompat::onPlayerTick);
            MinecraftForge.EVENT_BUS.addListener(NomadicTentsCompat::onServerTick);
        }
    }
}
