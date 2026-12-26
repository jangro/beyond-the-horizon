package bth.tweaks.compat.mapmarkers;

import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.client.event.MapIconEvent;
import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.mehvahdjukaar.moonlight.api.map.markers.MapBlockMarker;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.Set;
import java.util.function.Consumer;

/**
 * Client-only: shows the markers of paper maps (Supplementaries/Moonlight structure icons, waystones,
 * banners, vanilla explorer targets) on the FTB Chunks minimap and large map.
 *
 * Moonlight calls its dynamic client marker hook each time a map update packet has been applied, with
 * the map's centre, dimension and markers already filled in; we read the map there and add nothing.
 * Only loaded when both FTB Chunks and Moonlight are present.
 */
public final class MapMarkersClient {
    private static int saveTimer;

    private MapMarkersClient() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, MapMarkersConfig.SPEC, "bthtweaks-client.toml");
        MapDataRegistry.addDynamicClientMarkersEvent((mapId, data) -> {
            try {
                MarkerStore.onMapData(mapId, data);
            } catch (Throwable t) {
                // Never break map syncing over a marker we failed to read.
            }
            return Set.<MapBlockMarker<?>>of();
        });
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
        if (event.phase == TickEvent.Phase.END && ++saveTimer >= 200) {
            saveTimer = 0;
            MarkerStore.saveIfDirty();
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        MarkerStore.unload();
    }
}
