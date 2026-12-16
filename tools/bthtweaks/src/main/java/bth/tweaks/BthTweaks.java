package bth.tweaks;

import bth.tweaks.compat.AlexsCavesCompat;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** Pack-specific fixes and tweaks for Beyond the Horizon; most logic lives in the mixins. */
@Mod("bthtweaks")
public class BthTweaks {
    public BthTweaks() {
        if (ModList.get().isLoaded("alexscaves")) {
            MinecraftForge.EVENT_BUS.addListener(AlexsCavesCompat::onLevelLoad);
        }
    }
}
