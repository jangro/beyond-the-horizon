package bth.tweaks;

import bth.tweaks.compat.AlexsCavesCompat;
import bth.tweaks.compat.DesertTemplesCompat;
import bth.tweaks.compat.MountControls;
import bth.tweaks.compat.MountControlsClient;
import bth.tweaks.compat.LightmansCurrencyCompat;
import bth.tweaks.compat.NomadicTentsCompat;
import bth.tweaks.compat.SolValheimCompat;
import bth.tweaks.compat.TeleportDismount;
import bth.tweaks.compat.bloodmoon.BloodMoon;
import bth.tweaks.compat.dragoncall.DragonCall;
import bth.tweaks.compat.dragoncall.DragonCallClient;
import bth.tweaks.compat.mapmarkers.MapMarkersClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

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
        BloodMoon.register(FMLJavaModLoadingContext.get().getModEventBus());
        MountControls.register();
        MinecraftForge.EVENT_BUS.addListener(TeleportDismount::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(TeleportDismount::onServerStopped);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MountControlsClient.register(FMLJavaModLoadingContext.get().getModEventBus());
            if (ModList.get().isLoaded("ftbchunks") && ModList.get().isLoaded("moonlight")) {
                MapMarkersClient.register();
            }
        }
        if (ModList.get().isLoaded("dragonmounts")) {
            DragonCall.register();
            if (FMLEnvironment.dist == Dist.CLIENT) {
                DragonCallClient.register(FMLJavaModLoadingContext.get().getModEventBus());
            }
        }
        if (ModList.get().isLoaded("nomadictents")) {
            MinecraftForge.EVENT_BUS.addListener(NomadicTentsCompat::onPlayerTick);
            MinecraftForge.EVENT_BUS.addListener(NomadicTentsCompat::onServerTick);
            MinecraftForge.EVENT_BUS.addListener(NomadicTentsCompat::onChangedDimension);
        }
        if (ModList.get().isLoaded("sol_valheim")) {
            MinecraftForge.EVENT_BUS.addListener(SolValheimCompat::onClone);
        }
    }
}
