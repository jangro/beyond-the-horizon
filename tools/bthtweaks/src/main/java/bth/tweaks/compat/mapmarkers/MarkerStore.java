package bth.tweaks.compat.mapmarkers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import net.mehvahdjukaar.moonlight.api.map.CustomMapDecoration;
import net.mehvahdjukaar.moonlight.api.map.ExpandedMapData;
import net.mehvahdjukaar.moonlight.api.map.client.DecorationRenderer;
import net.mehvahdjukaar.moonlight.api.map.client.MapDecorationClientManager;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Remembers the markers of every map the player has carried or been near in an item frame, per server
 * and per map id, in bthtweaks/map_markers/<server>.json. A map's entry is replaced when it has changed
 * and the player is near it again, so removed banners/markers disappear too. Client-only.
 */
public final class MarkerStore {
    private static final Logger LOG = LoggerFactory.getLogger("bthtweaks/map_markers");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type FILE_TYPE = new TypeToken<Map<String, List<Marker>>>() {}.getType();
    /** Vanilla decorations that are not landmarks. */
    private static final Set<String> SKIPPED_VANILLA = Set.of(
        "PLAYER", "FRAME", "RED_MARKER", "BLUE_MARKER", "PLAYER_OFF_MAP", "PLAYER_OFF_LIMITS");

    /**
     * One landmark. kind is "vanilla" (icon = index in textures/map/map_icons.png) or "moonlight"
     * (tex = sprite in Moonlight's map marker atlas). prec is the map's blocks per marker step.
     */
    public record Marker(String dim, String kind, String tex, int icon, int x, int z, String name, int prec) {}

    /** Moonlight's marker for structures without their own icon; its name comes from the map item. */
    private static final String GENERIC_STRUCTURE = "moonlight:generic_structure";
    private static final List<String> TITLE_SUFFIXES = List.of(" Explorer Map", " Pathfinder Map", " Map");
    /** Map names (after the suffix is cut) that say nothing about the place; the whole name is used then. */
    private static final Set<String> GENERIC_TITLES = Set.of("Map", "Adventurer", "Weathered", "Explorer", "Treasure");

    /** A marker the player pinned: shown at the minimap edge and as an in-world icon. */
    public record Pin(String dim, String kind, String tex, int x, int z) {}

    /** What one server's file holds. */
    private static final class SaveFile {
        Map<String, List<Marker>> maps = new LinkedHashMap<>();
        List<Pin> pins = new ArrayList<>();
        /** Markers the player hid (Shift+right-click); same loose matching as pins. */
        List<Pin> hidden = new ArrayList<>();
        /** The marker focused with Shift+click, and the waypoints that were on before it (null = no focus). */
        Pin focus;
        List<Pin> beforeFocus;
        /** Every marker hidden (Shift+click on the large map's markers button). */
        boolean hideAll;
    }

    private static String loadedKey;
    private static Map<String, List<Marker>> byMap = new LinkedHashMap<>();
    private static List<Pin> pins = new ArrayList<>();
    private static List<Pin> hidden = new ArrayList<>();
    private static Pin focus;
    private static List<Pin> beforeFocus;
    private static boolean hideAll;
    /** Hidden markers drawn dimmed on the maps; only for as long as the large map is open. */
    private static boolean showHidden;
    /** Maps with data newer than what was recorded; see recordNearbyMaps. */
    private static final Set<Integer> PENDING = new HashSet<>();
    private static boolean warned;
    private static boolean dirty;
    private static int version;
    private static final Map<String, ResourceLocation> TEXTURE_CACHE = new HashMap<>();
    private static Field textureIdField;

    private MarkerStore() {}

    /** A map's data changed on this client; it is recorded once the player is near the map itself. */
    public static void markUpdated(int mapId) {
        PENDING.add(mapId);
    }

    /**
     * Records the updated maps that the player carries or that hang in an item frame loaded on this
     * client. The server sends framed maps to everyone in the dimension, however far away, and often
     * only once, so updates of maps that aren't nearby wait here until the player gets to them.
     */
    public static void recordNearbyMaps() {
        if (PENDING.isEmpty() || !MapMarkersConfig.ENABLED.get()) return;
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91073_ == null || !ensureLoaded()) return;
        Inventory inv = mc.f_91074_.m_150109_();
        for (int i = 0; i < inv.m_6643_(); i++) recordIfUpdated(inv.m_8020_(i), mc.f_91073_);
        for (Entity e : mc.f_91073_.m_104735_()) {
            if (PENDING.isEmpty()) return;
            if (e instanceof ItemFrame frame) recordIfUpdated(frame.m_31822_(), mc.f_91073_);
        }
    }

    private static void recordIfUpdated(ItemStack stack, Level level) {
        if (stack.m_41720_() != Items.f_42573_) return;
        Integer id = MapItem.m_151131_(stack);
        if (id == null || !PENDING.remove(id)) return;
        MapItemSavedData data = MapItem.m_151128_(id, level);
        if (data == null || data.f_77887_ == null) return;
        try {
            record(id, data, usefulTitle(stack));
        } catch (Exception e) {
            if (!warned) LOG.warn("Could not read the markers of map {} (further failures are not logged)", id, e);
            warned = true;
        }
    }

    private static void record(int mapId, MapItemSavedData data, String mapTitle) {
        String dim = data.f_77887_.m_135782_().toString();
        int step = 1 << data.f_77890_;
        String key = dim + "|" + mapId;
        List<Marker> old = byMap.get(key);
        List<Marker> found = new ArrayList<>();
        for (MapDecoration d : data.m_164811_()) {
            MapDecoration.Type type = d.m_77803_();
            if (SKIPPED_VANILLA.contains(type.name()) || onEdge(d.m_77804_(), d.m_77805_())) continue;
            String own = nameOf(d.m_77810_());
            // Mods reuse the vanilla landmark icons (RED_X, MANSION...) for their own places, so the
            // map's name says more than the icon; banners are named on their own.
            boolean landmark = !type.name().endsWith("_BANNER");
            String name = own != null ? own : landmark && mapTitle != null ? vanillaTitle(type.name(), mapTitle) : vanillaName(type.name());
            Marker m = new Marker(dim, "vanilla", type.name(), type.m_77853_(),
                worldPos(data.f_256718_, d.m_77804_(), step), worldPos(data.f_256789_, d.m_77805_(), step), name, step);
            found.add(own == null && landmark && mapTitle == null ? keepOldName(m, old) : m);
        }
        if ((Object) data instanceof ExpandedMapData expanded) {
            for (CustomMapDecoration d : expanded.getCustomDecorations().values()) {
                if (d == null || onEdge(d.getX(), d.getY())) continue;
                ResourceLocation typeId = Utils.getID(d.getType());
                if (typeId == null || isWaystone(typeId.toString())) continue;
                String own = nameOf(d.getDisplayName());
                boolean generic = typeId.toString().equals(GENERIC_STRUCTURE);
                String name = own != null ? own : generic && mapTitle != null ? mapTitle : prettify(typeId.m_135815_());
                Marker m = new Marker(dim, "moonlight", textureFor(d, typeId).toString(), 0,
                    worldPos(data.f_256718_, d.getX(), step), worldPos(data.f_256789_, d.getY(), step), name, step);
                found.add(own == null && generic && mapTitle == null ? keepOldName(m, old) : m);
            }
        }
        if (found.isEmpty() ? old == null : found.equals(old)) return;
        announceNew(found);
        if (found.isEmpty()) byMap.remove(key); else byMap.put(key, found);
        dirty = true;
        version++;
        MapMarkersClient.refreshMinimap();
    }

    /** Tells the player about places that no recorded map had yet: by name, or just how many when it's a lot. */
    private static void announceNew(List<Marker> found) {
        Player player = Minecraft.m_91087_().f_91074_;
        if (player == null || !MapMarkersConfig.ANNOUNCE_NEW.get()) return;
        List<Marker> fresh = new ArrayList<>();
        for (Marker m : found) if (!isRecorded(m)) fresh.add(m);
        if (fresh.size() > 3) {
            player.m_5661_(Component.m_237113_("\u00a7e" + fresh.size() + " new markers\u00a7r added to your map"), false);
            return;
        }
        for (Marker m : fresh) {
            player.m_5661_(Component.m_237113_("\u00a7e" + m.name() + "\u00a7r added to your map \u00a77(X " + m.x() + ", Z " + m.z() + ")"), false);
        }
    }

    private static boolean isRecorded(Marker m) {
        for (List<Marker> list : byMap.values()) {
            for (Marker k : list) if (samePlace(k, m)) return true;
        }
        return false;
    }

    /** The same landmark, allowing for the coarser of the two maps. */
    private static boolean samePlace(Marker a, Marker b) {
        int slack = Math.max(a.prec(), b.prec());
        return a.dim().equals(b.dim()) && a.kind().equals(b.kind()) && a.tex().equals(b.tex())
            && Math.abs(a.x() - b.x()) <= slack && Math.abs(a.z() - b.z()) <= slack;
    }

    /**
     * Markers in one dimension, merged across maps: the most precise copy of each landmark wins.
     * Hidden markers are left out unless showing hidden markers is on (they are then drawn dimmed).
     */
    public static List<Marker> markersIn(String dim) {
        if (!ensureLoaded()) return List.of();
        List<Marker> merged = mergedIn(dim);
        if (showHidden || (hidden.isEmpty() && focus == null && !hideAll)) return merged;
        List<Marker> shown = new ArrayList<>(merged.size());
        for (Marker m : merged) if (!isHidden(m)) shown.add(m);
        return shown;
    }

    private static List<Marker> mergedIn(String dim) {
        List<Marker> all = new ArrayList<>();
        for (List<Marker> list : byMap.values()) {
            for (Marker m : list) if (m.dim().equals(dim) && !isWaystone(m.tex())) all.add(m);
        }
        all.sort(Comparator.comparingInt(Marker::prec));
        List<Marker> kept = new ArrayList<>();
        outer:
        for (Marker m : all) {
            for (Marker k : kept) if (samePlace(k, m)) continue outer;
            kept.add(m);
        }
        return kept;
    }

    public static int version() {
        return version;
    }

    public static void saveIfDirty() {
        if (!dirty || loadedKey == null) return;
        Path file = fileFor(loadedKey);
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            SaveFile out = new SaveFile();
            out.maps = byMap;
            out.pins = pins;
            out.hidden = hidden;
            out.focus = focus;
            out.beforeFocus = beforeFocus;
            out.hideAll = hideAll;
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(out, w);
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            dirty = false;
        } catch (Exception e) {
            LOG.warn("Could not save map markers to {}", file, e);
        }
    }

    /** Leaving a world or server: write what we have and forget it. */
    public static void unload() {
        saveIfDirty();
        loadedKey = null;
        byMap = new LinkedHashMap<>();
        pins = new ArrayList<>();
        hidden = new ArrayList<>();
        clearFocus();
        hideAll = false;
        PENDING.clear();
        MarkerOutline.clearCache();
        version++;
    }

    public static boolean isPinned(Marker m) {
        return find(pins, m) != null;
    }

    /** Hidden for any reason: by hand, while another marker is focused, or with every marker hidden. */
    public static boolean isHidden(Marker m) {
        return hideAll || (focus != null && !isFocused(m)) || isHiddenByHand(m);
    }

    /** Hidden with Shift+right-click; stays hidden through focusing and un-focusing. */
    public static boolean isHiddenByHand(Marker m) {
        return find(hidden, m) != null;
    }

    public static boolean isFocused(Marker m) {
        return focus != null && find(List.of(focus), m) != null;
    }

    public static boolean hideAll() {
        return hideAll;
    }

    public static boolean showHidden() {
        return showHidden;
    }

    public static void setShowHidden(boolean on) {
        if (showHidden == on) return;
        showHidden = on;
        version++;
        MapMarkersClient.refreshMinimap();
    }

    /** Right-click on the large map: turn the marker's in-world waypoint on or off. */
    public static void togglePin(Marker m) {
        toggle(pins, m);
    }

    /**
     * Shift+right-click on the large map: hide the marker by hand, or bring one hidden by hand back.
     * Hiding the focused marker ends the focus but leaves everything hidden: the waypoints and
     * markers from before the focus come back with the markers button (Shift+click).
     */
    public static void toggleHidden(Marker m) {
        if (isFocused(m)) {
            List<Pin> restore = new ArrayList<>(beforeFocus);
            Pin pin = find(restore, m);
            if (pin != null) restore.remove(pin);
            pins = restore;
            clearFocus();
            hideAll = true;
        }
        if (toggle(hidden, m)) {
            Pin pin = find(pins, m);
            if (pin != null) pins.remove(pin);
        }
    }

    /**
     * Shift+click on the large map. On an unfocused marker: remember which waypoints are on, turn
     * them off and hide every other marker; turn this one's waypoint on. Focusing another marker
     * while focused keeps the first remembered state. On the focused marker: put the markers and
     * waypoints from before back. Markers hidden by hand stay hidden throughout.
     */
    public static void toggleFocus(Marker m) {
        if (isFocused(m)) {
            pins = new ArrayList<>(beforeFocus);
            clearFocus();
        } else {
            if (focus == null) beforeFocus = new ArrayList<>(pins);
            hideAll = false;
            focus = new Pin(m.dim(), m.kind(), m.tex(), m.x(), m.z());
            pins = new ArrayList<>(List.of(focus));
        }
        changed();
    }

    /** Shift+click on the markers button: hide every marker and waypoint, or show them again. */
    public static void toggleHideAll() {
        if (focus != null) {
            pins = new ArrayList<>(beforeFocus);
            clearFocus();
        }
        hideAll = !hideAll;
        changed();
    }

    private static void clearFocus() {
        focus = null;
        beforeFocus = null;
    }

    private static void changed() {
        dirty = true;
        version++;
        MapMarkersClient.refreshMinimap();
    }

    /** Adds or removes m in list; returns true when it was added. */
    private static boolean toggle(List<Pin> list, Marker m) {
        Pin existing = find(list, m);
        if (existing != null) list.remove(existing);
        else list.add(new Pin(m.dim(), m.kind(), m.tex(), m.x(), m.z()));
        changed();
        return existing == null;
    }

    /** Matches loosely: a more precise copy of the landmark may sit a few blocks away. */
    private static Pin find(List<Pin> list, Marker m) {
        int slack = Math.max(m.prec(), 2);
        for (Pin p : list) {
            if (p.dim().equals(m.dim()) && p.kind().equals(m.kind()) && p.tex().equals(m.tex())
                && Math.abs(p.x() - m.x()) <= slack && Math.abs(p.z() - m.z()) <= slack) return p;
        }
        return null;
    }

    private static boolean ensureLoaded() {
        String key = currentKey();
        if (key == null) return false;
        if (key.equals(loadedKey)) return true;
        saveIfDirty();
        loadedKey = key;
        byMap = new LinkedHashMap<>();
        pins = new ArrayList<>();
        hidden = new ArrayList<>();
        clearFocus();
        hideAll = false;
        dirty = false;
        version++;
        Path file = fileFor(key);
        if (Files.isRegularFile(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonElement json = JsonParser.parseReader(r);
                if (json.isJsonObject() && json.getAsJsonObject().has("maps")) {
                    SaveFile read = GSON.fromJson(json, SaveFile.class);
                    if (read.maps != null) byMap = new LinkedHashMap<>(read.maps);
                    if (read.pins != null) pins = new ArrayList<>(read.pins);
                    if (read.hidden != null) hidden = new ArrayList<>(read.hidden);
                    if (read.focus != null && read.beforeFocus != null) {
                        focus = read.focus;
                        beforeFocus = new ArrayList<>(read.beforeFocus);
                    }
                    hideAll = read.hideAll;
                } else {
                    // First test builds saved only the map table.
                    Map<String, List<Marker>> read = GSON.fromJson(json, FILE_TYPE);
                    if (read != null) byMap = new LinkedHashMap<>(read);
                }
            } catch (Exception e) {
                LOG.warn("Could not read map markers from {}", file, e);
            }
        }
        return true;
    }

    /** One file per server address, or per singleplayer save folder (world names are not unique). */
    private static String currentKey() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) return null;
        IntegratedServer local = mc.m_91092_();
        if (local != null) return "sp_" + local.m_129843_(LevelResource.f_78182_).toAbsolutePath().normalize().getFileName();
        ServerData server = mc.m_91089_();
        return server != null ? "mp_" + server.f_105363_ : null;
    }

    private static Path fileFor(String key) {
        String safe = key.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_");
        return Minecraft.m_91087_().f_91069_.toPath().resolve("bthtweaks").resolve("map_markers").resolve(safe + ".json");
    }

    /** Map decoration coordinates are half-pixels from the map centre: step/2 blocks each. */
    private static int worldPos(int center, byte coord, int step) {
        return center + (coord * step) / 2;
    }

    /**
     * Waystones are left to FTB XMod Compat, which puts them on the FTB maps straight from the
     * Waystones mod at their exact position; showing the map's copy too would double them.
     */
    private static boolean isWaystone(String id) {
        int colon = id.indexOf(':');
        return id.substring(colon + 1).contains("waystone");
    }

    /** Off-map decorations are pinned to the map border, so their position means nothing. */
    private static boolean onEdge(byte x, byte y) {
        return x <= -127 || x >= 127 || y <= -127 || y >= 127;
    }

    /** The sprite Moonlight draws this decoration with; usually the type id itself. */
    private static ResourceLocation textureFor(CustomMapDecoration d, ResourceLocation typeId) {
        return TEXTURE_CACHE.computeIfAbsent(typeId.toString(), k -> {
            try {
                DecorationRenderer<?> renderer = MapDecorationClientManager.getRenderer(d);
                if (renderer != null) {
                    if (textureIdField == null) {
                        textureIdField = DecorationRenderer.class.getDeclaredField("textureId");
                        textureIdField.setAccessible(true);
                    }
                    Object tex = textureIdField.get(renderer);
                    if (tex instanceof ResourceLocation rl) return rl;
                }
            } catch (Exception e) {
                LOG.debug("No renderer texture for {}", typeId, e);
            }
            return typeId;
        });
    }

    private static String nameOf(Component name) {
        String s = name == null ? "" : name.getString();
        return s.isBlank() ? null : s;
    }

    /**
     * The map's name without "Explorer Map" and the like; the whole name when what is left says nothing
     * ("Adventurer Map" stays "Adventurer Map"). Null only for a plain, unnamed "Map".
     */
    private static String usefulTitle(ItemStack stack) {
        String full = stack.m_41786_().getString().trim();
        if (full.isEmpty() || full.equals("Map")) return null;
        String title = full;
        for (String suffix : TITLE_SUFFIXES) {
            if (title.endsWith(suffix) && title.length() > suffix.length()) {
                title = title.substring(0, title.length() - suffix.length()).trim();
                break;
            }
        }
        return title.isEmpty() || GENERIC_TITLES.contains(title) ? full : title;
    }

    /** Vanilla's own maps: "Woodland Explorer Map" gives "Woodland", which the icon's name completes. */
    private static String vanillaTitle(String type, String mapTitle) {
        String own = vanillaName(type);
        return own.startsWith(mapTitle) ? own : mapTitle;
    }

    /** This copy of the map has no name of its own: keep the better name read from another copy. */
    private static Marker keepOldName(Marker m, List<Marker> old) {
        if (old == null) return m;
        for (Marker o : old) {
            if (o.kind().equals(m.kind()) && o.tex().equals(m.tex()) && o.x() == m.x() && o.z() == m.z()) {
                return new Marker(m.dim(), m.kind(), m.tex(), m.icon(), m.x(), m.z(), o.name(), m.prec());
            }
        }
        return m;
    }

    private static String vanillaName(String type) {
        return switch (type) {
            case "MANSION" -> "Woodland Mansion";
            case "MONUMENT" -> "Ocean Monument";
            case "RED_X" -> "Buried Treasure";
            case "TARGET_X", "TARGET_POINT" -> "Target";
            default -> type.endsWith("_BANNER") ? "Banner" : prettify(type);
        };
    }

    private static String prettify(String id) {
        String path = id.substring(id.lastIndexOf('/') + 1).replace('_', ' ').toLowerCase();
        StringBuilder out = new StringBuilder(path.length());
        boolean up = true;
        for (char c : path.toCharArray()) {
            out.append(up ? Character.toUpperCase(c) : c);
            up = c == ' ';
        }
        return out.toString();
    }
}
