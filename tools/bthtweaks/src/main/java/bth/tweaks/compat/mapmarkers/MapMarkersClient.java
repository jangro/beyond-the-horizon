package bth.tweaks.compat.mapmarkers;

import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.client.event.MapIconEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.function.Consumer;

/**
 * Client-only: shows the markers of paper maps (Supplementaries/Moonlight structure icons, waystones,
 * banners, vanilla explorer targets) on the FTB Chunks minimap and large map.
 *
 * MapDataAppliedMixin marks a map as updated once its packet has been fully applied; the client tick
 * then records it if the player carries the map or is near it in an item frame.
 * Only loaded when both FTB Chunks and Moonlight are present.
 */
public final class MapMarkersClient {
    private static int ticks;

    private MapMarkersClient() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, MapMarkersConfig.SPEC, "bthtweaks-client.toml");
        Consumer<MapIconEvent> addIcons = MapMarkersClient::addIcons;
        MapIconEvent.MINIMAP.register(addIcons);
        MapIconEvent.LARGE_MAP.register(addIcons);
        MinecraftForge.EVENT_BUS.addListener(MapMarkersClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(MapMarkersClient::onLoggingOut);
    }

    private static void addIcons(MapIconEvent event) {
        if (!MapMarkersConfig.ENABLED.get()) return;
        for (MarkerStore.Marker m : MarkerStore.markersIn(event.getDimension().m_135782_().toString())) {
            event.add(new MarkerIcon(m, event.getDimension()));
        }
    }

    static void refreshMinimap() {
        try {
            FTBChunksAPI.clientApi().requestMinimapIconRefresh();
        } catch (Throwable ignored) {
            // FTB Chunks client not ready yet.
        }
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        if (ticks % 20 == 0) MarkerStore.recordNearbyMaps();
        if (ticks % 200 == 0) MarkerStore.saveIfDirty();
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        MarkerStore.unload();
    }
}
