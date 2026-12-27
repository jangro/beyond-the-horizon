package bth.tweaks.compat.mapmarkers;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftbchunks.api.client.icon.MapIcon;
import dev.ftb.mods.ftbchunks.api.client.icon.MapType;
import dev.ftb.mods.ftbchunks.client.gui.LargeMapScreen;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.mehvahdjukaar.moonlight.api.map.client.MapDecorationClientManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A remembered paper-map marker drawn on the FTB Chunks minimap and large map. */
public final class MarkerIcon implements MapIcon {
    private static final ResourceLocation VANILLA_ICONS = new ResourceLocation("minecraft", "textures/map/map_icons.png");

    private final MarkerStore.Marker marker;
    private final ResourceKey<Level> dimension;
    private final Vec3 pos;
    private final ResourceLocation sprite;

    public MarkerIcon(MarkerStore.Marker marker, ResourceKey<Level> dimension) {
        this.marker = marker;
        this.dimension = dimension;
        this.pos = new Vec3(marker.x() + 0.5, 64, marker.z() + 0.5);
        this.sprite = marker.kind().equals("moonlight") ? ResourceLocation.m_135820_(marker.tex()) : null;
    }

    /**
     * Only x/z matter on the maps. For the in-world icon of a pinned marker the height is the
     * player's eye level, so it floats on the horizon in the landmark's direction.
     */
    @Override
    public Vec3 getPos(float partialTick) {
        Player player = Minecraft.m_91087_().f_91074_;
        return player == null ? pos : new Vec3(pos.f_82479_, player.m_20188_(), pos.f_82481_);
    }

    @Override
    public boolean isVisible(MapType type, double distanceToPlayer, boolean outsideVisibleArea) {
        boolean hidden = MarkerStore.isHidden(marker);
        // Showing hidden markers (dimmed) is for picking them on the large map only.
        if (hidden && !type.isLargeMap()) return false;
        boolean pinned = MarkerStore.isPinned(marker);
        if (type.isWorldIcon()) return pinned && MapMarkersConfig.SHOW_PINNED_IN_WORLD.get();
        if (type.isMinimap()) return MapMarkersConfig.SHOW_ON_MINIMAP.get() && (pinned || !outsideVisibleArea);
        return MapMarkersConfig.SHOW_ON_LARGE_MAP.get();
    }

    /** Pinned markers stay on the minimap's rim, pointing the way, like waypoints do. */
    @Override
    public boolean isIconOnEdge(MapType type, boolean outsideVisibleArea) {
        return type.isMinimap() && MarkerStore.isPinned(marker) && !MarkerStore.isHidden(marker);
    }

    @Override
    public double getIconScale(MapType type) {
        boolean pinned = MarkerStore.isPinned(marker);
        if (!type.isLargeMap()) return 1;
        // FTB shrinks icons to 6 pixels when zoomed out, too small to notice on an unexplored area.
        double scale = pinned ? 1.5 : 1;
        if (Minecraft.m_91087_().f_91080_ instanceof ScreenWrapper w && w.getGui() instanceof LargeMapScreen map) {
            scale = Math.max(scale, (pinned ? 14 : 10) * 128.0 / map.getRegionTileSize());
        }
        return scale;
    }

    @Override
    public int getPriority() {
        return MarkerStore.isPinned(marker) ? 100 : 0;
    }

    @Override
    public void addTooltip(TooltipList list) {
        list.string(marker.name());
        MapIcon.super.addTooltip(list);
        if (MarkerStore.isHiddenByHand(marker)) {
            list.string("\u00a78Hidden");
            list.string("\u00a77Shift+right-click: show again");
            return;
        }
        if (MarkerStore.isHidden(marker)) {
            list.string(MarkerStore.hideAll()
                ? "\u00a78Hidden: all markers are hidden (Shift+click the markers button)"
                : "\u00a78Hidden while another waypoint is focused");
            if (!MarkerStore.hideAll()) list.string("\u00a77Shift+click: focus this one instead");
            list.string("\u00a77Shift+right-click: keep it hidden afterwards too");
            return;
        }
        boolean on = MarkerStore.isPinned(marker);
        boolean focused = MarkerStore.isFocused(marker);
        list.string(on ? "\u00a7aIn-world waypoint: ON" : "\u00a78In-world waypoint: OFF");
        if (focused) list.string("\u00a7bFocused: other waypoints paused");
        list.string(on ? "\u00a77Right-click: turn waypoint off" : "\u00a77Right-click: turn waypoint on");
        list.string(focused
            ? "\u00a77Shift+click: bring the other waypoints back"
            : "\u00a77Shift+click: show only this waypoint");
        list.string(focused
            ? "\u00a77Shift+right-click: hide this marker (others stay off)"
            : "\u00a77Shift+right-click: hide this marker");
    }

    @Override
    public boolean onMousePressed(BaseScreen screen, MouseButton button) {
        boolean shift = Screen.m_96638_();
        if (button.isLeft()) {
            // Plain left-click stays FTB's (drag the map); Shift+click focuses this waypoint.
            if (!shift || MarkerStore.isHiddenByHand(marker) || MarkerStore.hideAll()) return false;
            MarkerStore.toggleFocus(marker);
        } else if (button.isRight()) {
            if (shift) MarkerStore.toggleHidden(marker);
            else if (!MarkerStore.isHidden(marker)) MarkerStore.togglePin(marker);
        } else {
            return false;
        }
        LargeMapScreen.refreshIconsIfOpen();
        return true;
    }

    @Override
    public boolean onKeyPressed(BaseScreen screen, Key key) {
        return false;
    }

    @Override
    public void draw(MapType type, GuiGraphics g, int x, int y, int w, int h, boolean outsideVisibleArea, int iconAlpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        float alpha = iconAlpha / 255F * (MarkerStore.isHidden(marker) ? 0.35F : 1F);
        g.m_280246_(1F, 1F, 1F, alpha);
        if (sprite != null) {
            TextureAtlasSprite s = MapDecorationClientManager.getAtlasSprite(sprite);
            MarkerOutline.ofSprite(sprite, s).draw(g, x, y, w, h);
            g.m_280159_(x, y, 0, w, h, s);
        } else {
            int icon = marker.icon();
            MarkerOutline.ofVanilla(VANILLA_ICONS, icon).draw(g, x, y, w, h);
            g.m_280411_(VANILLA_ICONS, x, y, w, h, (icon % 16) * 8F, (icon / 16) * 8F, 8, 8, 128, 128);
        }
        g.m_280246_(1F, 1F, 1F, 1F);
    }
}
