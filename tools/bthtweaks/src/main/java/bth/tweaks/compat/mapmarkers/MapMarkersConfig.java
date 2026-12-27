package bth.tweaks.compat.mapmarkers;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client options for copying paper-map markers onto the FTB Chunks maps (config/bthtweaks-client.toml). */
public final class MapMarkersConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue SHOW_ON_MINIMAP;
    public static final ForgeConfigSpec.BooleanValue SHOW_ON_LARGE_MAP;
    public static final ForgeConfigSpec.BooleanValue SHOW_PINNED_IN_WORLD;
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE_NEW;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("map_markers");
        ENABLED = b.comment("Copy the markers of maps you have seen (structures, banners...) onto the FTB Chunks maps.")
            .define("enabled", true);
        SHOW_ON_MINIMAP = b.comment("Show those markers on the minimap.")
            .define("show_on_minimap", true);
        SHOW_ON_LARGE_MAP = b.comment("Show those markers on the large map (M).")
            .define("show_on_large_map", true);
        SHOW_PINNED_IN_WORLD = b.comment("Show markers whose waypoint is on (right-click one on the large map) as floating icons in the world, like FTB waypoints but without a beam.")
            .define("show_pinned_in_world", true);
        ANNOUNCE_NEW = b.comment("Say in chat when a new marker is added to your map.")
            .define("announce_new_markers", true);
        b.pop();
        SPEC = b.build();
    }

    private MapMarkersConfig() {}
}
